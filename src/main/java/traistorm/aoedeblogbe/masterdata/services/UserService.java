package traistorm.aoedeblogbe.masterdata.services;

import org.hibernate.query.NativeQuery;
import org.hibernate.transform.Transformers;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import traistorm.aoedeblogbe.RoleConstant;
import traistorm.aoedeblogbe.constants.ApiMessageConstant;
import traistorm.aoedeblogbe.constants.HostConstant;
import traistorm.aoedeblogbe.constants.UserInfoConstant;
import traistorm.aoedeblogbe.core.BadRequestAlertException;
import traistorm.aoedeblogbe.core.CrudService;
import traistorm.aoedeblogbe.dtos.*;
import traistorm.aoedeblogbe.masterdata.models.Role;
import traistorm.aoedeblogbe.masterdata.models.User;
import traistorm.aoedeblogbe.masterdata.models.UserRole;
import traistorm.aoedeblogbe.masterdata.repositories.RoleRepository;
import traistorm.aoedeblogbe.masterdata.repositories.UserRepository;
import traistorm.aoedeblogbe.security.config.JwtTokenProvider;
import traistorm.aoedeblogbe.security.models.CustomUserDetail;
import traistorm.aoedeblogbe.security.services.UserDetailService;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class UserService extends CrudService<User, Long> {
    @Value("${imgbb.api-upload-url}")
    private String apiUploadUrl;

    @Value("${imgbb.api-key}")
    private String apiKey;

    Logger logger = LoggerFactory.getLogger(User.class);

    private UserRepository userRepository;

    private JwtTokenProvider tokenProvider;

    private AuthenticationManager authenticationManager;

    private UserDetailService userServiceSpringSecurity;

    private RoleRepository roleRepository;

    private UserRoleService userRoleService;

    @Autowired
    public void setAuthenticationManager(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Autowired
    public void setUserRepository(UserRepository userRepository) {
        this.repository = this.userRepository = userRepository;
    }

    @Autowired
    public void setUserRoleService(UserRoleService userRoleService) {
        this.userRoleService = userRoleService;
    }

    @Autowired
    public void setTokenProvider(JwtTokenProvider jwtTokenProvider) {
        this.tokenProvider = jwtTokenProvider;
    }

    @Lazy
    @Autowired
    public void setUserServiceSpringSecurity(UserDetailService userServiceSpringSecurity, RoleRepository roleRepository) {
        this.userServiceSpringSecurity = userServiceSpringSecurity;
        this.roleRepository = roleRepository;
    }
    @PersistenceContext
    EntityManager entityManager;

    @Override
    protected void beforeCreate(User entity) {
        super.beforeCreate(entity);
        if (Objects.nonNull(entity.getPassword())) {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            entity.setPassword(encoder.encode(entity.getPassword()));
        }
    }

    public User findByUsername(String username)
    {
        return userRepository.findByUsername(username);
    }
    public User findById(Long id)
    {
        if (userRepository.findById(id).isPresent())
        {
            return userRepository.findById((id)).get();
        }
        return null;
    }
    public List<UserDTO> test() {
        Query q = entityManager.createNativeQuery("SELECT user.id, username, password, roleId, name FROM user INNER JOIN user_role ON user.id = user_role.userId " +
                "INNER JOIN role ON user_role.roleId = role.id");
        q = q.unwrap(NativeQuery.class).setResultTransformer(Transformers.aliasToBean(UserDTO.class));
        return q.getResultList();
    }
    public void save(User user) {
        userRepository.save(user);
    }

    public ResponseEntity<String> login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        username,
                        password
                )
        );

        String jwt = tokenProvider.generateToken((CustomUserDetail) authentication.getPrincipal());
        List<GrantedAuthority> grantedAuthorityList = new ArrayList<GrantedAuthority>();
        Collection<GrantedAuthority> authorities = (Collection<GrantedAuthority>) authentication.getAuthorities();
        grantedAuthorityList.addAll(authorities);

        List<String> roleList = new ArrayList<>();
        boolean isAdmin = false;
        for (GrantedAuthority grantedAuthority : authorities) {
            if (Objects.equals(grantedAuthority.toString(), RoleConstant.ROLE_ADMIN)) {
                isAdmin = true;
            }
            roleList.add(grantedAuthority.toString());
        }
        JSONObject jsonObject = new JSONObject();

        User user = findById(tokenProvider.getUserIdFromJWT(jwt));
        jsonObject.put("role", roleList);
        jsonObject.put("token", jwt);
        jsonObject.put("id", user.getId());
        jsonObject.put("fullName", user.getFullName());
        jsonObject.put("username", user.getUsername());
        jsonObject.put("avatarUrl", user.getAvatarUrl());
        jsonObject.put("isAdmin", isAdmin);
        //System.out.println(jsonObject);
        // jsonObject.put("token", roleList);

        return new ResponseEntity<>(jsonObject.toString(), HttpStatus.OK);
    }

    public ResponseEntity<Map<String, List<String>>> getUserRole() {
        List<String> roleList = new ArrayList<>();
        Collection<SimpleGrantedAuthority> authorities = (Collection<SimpleGrantedAuthority>) SecurityContextHolder.getContext().getAuthentication().getAuthorities();
        for (SimpleGrantedAuthority simpleGrantedAuthority : authorities) {
            roleList.add(simpleGrantedAuthority.toString()) ;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("role", roleList);
        return null;
    }

    public ResponseEntity<String> checkLogin(String token) throws IOException {
        if (StringUtils.hasText(token) && tokenProvider.validateToken(token)) {
            // Lấy id user từ chuỗi jwt
            Long userId = tokenProvider.getUserIdFromJWT(token);
            // Lấy thông tin người dùng từ id
            UserDetails userDetails = userServiceSpringSecurity.loadUserById(userId);
            if (userDetails != null) {
                // Validate success
                JSONObject jsonObject = new JSONObject();
                User user = findById(userId);

                boolean isAdmin = false;
                List<String> roleList = new ArrayList<>();
                for (GrantedAuthority authority : userDetails.getAuthorities()) {
                    if (Objects.equals(authority.toString(), RoleConstant.ROLE_ADMIN)) {
                        isAdmin = true;
                    }
                    roleList.add(authority.toString()) ;
                }
                userDetails.getAuthorities();
                jsonObject.put("role", roleList);
                jsonObject.put("token", token);
                jsonObject.put("id", user.getId());
                jsonObject.put("fullName", user.getFullName());
                jsonObject.put("username", user.getUsername());
                jsonObject.put("avatarUrl", user.getAvatarUrl());
                jsonObject.put("isAdmin", isAdmin);
                return new ResponseEntity<>(jsonObject.toString(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(ApiMessageConstant.USER_NOT_FOUND, HttpStatus.UNAUTHORIZED);
            }
        } else {
            // Validate fail
            return new ResponseEntity<>(ApiMessageConstant.TOKEN_INCORRECT, HttpStatus.UNAUTHORIZED);
        }
    }

    public ResponseEntity<String> updateActive(Long userId) throws IOException {
        User user = findById(userId);
        if (Objects.nonNull(user)) {
            // Validate success -> save active time
            user.setLastActive(System.currentTimeMillis());
            save(user);
            return new ResponseEntity<>(ApiMessageConstant.UPDATE_SUCCESS, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(ApiMessageConstant.USER_NOT_FOUND, HttpStatus.UNAUTHORIZED);
        }
    }

    public void changePassword(String currentPassword, String newPassword, String newPasswordRe, CustomUserDetail customUserDetail) {
        if (Objects.equals(currentPassword, newPassword)) {
            throw new BadRequestAlertException("Password not change", "Password", "passwordNotChange");
        }
        if (Objects.equals(newPassword, newPasswordRe)) {
            User user = customUserDetail.getUser();
            if (BCrypt.checkpw(currentPassword, user.getPassword())) {
                String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
                user.setPassword(hashedPassword);
                save(user);
            } else {
                throw new BadRequestAlertException(ApiMessageConstant.OLD_PASSWORD_NOT_CORRECT, "Password", "currentPasswordNotCorrect");
            }
        } else {
            throw new BadRequestAlertException(ApiMessageConstant.RE_ENTER_PASSWORD_NOT_MATCH, "Password", "reEnterPasswordNotMatch");
        }
    }

    public void updateInformation(User userUpdate, CustomUserDetail customUserDetail) {
        User user = customUserDetail.getUser();
        if (Objects.equals(userUpdate.getFullName().trim(), "") || Objects.equals(userUpdate.getBio().trim(), "")) {
            throw new BadRequestAlertException("Missing update info", "User", "MissingUpdateInfo");
        } else {
            user.setFullName(userUpdate.getFullName().trim());
            user.setBio(userUpdate.getBio().trim());
            save(user);
        }
    }

    public void updateAvatar(User userUpdate, CustomUserDetail customUserDetail) {
        User user = customUserDetail.getUser();
        if (Objects.equals(userUpdate.getAvatarUrl().trim(), "")) {
            throw new BadRequestAlertException("Missing update info", "User", "MissingUpdateInfo");
        } else {
            user.setAvatarUrl(userUpdate.getAvatarUrl().trim());
            save(user);
        }
    }

    public ResponseEntity<UploadImageProfileDTO> uploadImageProfile(MultipartFile imageFile, CustomUserDetail customUserDetail) {
        try {
            byte[] imageData = imageFile.getBytes();
            RestTemplate restTemplate = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("image", Base64.getEncoder().encodeToString(imageData));
            body.add("key", apiKey);
            body.add("name", "profile_image_" + customUserDetail.getUser().getUsername() + "_" + System.currentTimeMillis());

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            // Gửi yêu cầu POST
            ResponseEntity<String> response = restTemplate.exchange(apiUploadUrl, HttpMethod.POST, requestEntity, String.class);
            JSONObject jsonObject = new JSONObject(response.getBody());
            JSONObject data = (JSONObject) jsonObject.get("data");
            String url = (String) data.get("url");
            if (Objects.nonNull(url) && !url.trim().equals("")) {
                // Save user avatar url;
                User user = customUserDetail.getUser();
                user.setAvatarUrl(url);
                save(user);

                UploadImageProfileDTO uploadImageProfileDTO = new UploadImageProfileDTO();
                uploadImageProfileDTO.setUrl(url);
                return new ResponseEntity<>(uploadImageProfileDTO, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<IProfileDTO> getProfile(Long userId, Long profileId) {
        IProfileDTO IProfileDTO;
        if (Objects.nonNull(userId)) {
            IProfileDTO = userRepository.getProfile(userId, profileId, System.currentTimeMillis());
        } else {
            IProfileDTO = userRepository.getProfileFromGuess(profileId);
        }
        return new ResponseEntity<>(IProfileDTO, HttpStatus.OK);
    }

    public ResponseEntity<IProfileDTO> getProfileByUsername(Long userId, String username) {
        IProfileDTO IProfileDTO;
        if (Objects.nonNull(userId)) {
            IProfileDTO = userRepository.getProfileByUsername(userId, username, System.currentTimeMillis());
        } else {
            IProfileDTO = userRepository.getProfileByUsernameFromGuess(username);
        }
        return new ResponseEntity<>(IProfileDTO, HttpStatus.OK);
    }

    public ResponseEntity<User> signUp(SignUpDTO signUpDTO) {
        if (Objects.isNull(signUpDTO.getUsername()) || Objects.isNull(signUpDTO.getPassword())) {
            throw new BadRequestAlertException("Missing sign up information", "User", "MissingSignUpInfo");
        }
        String usernameRegexCheck = "^(?=.*[a-zA-Z])[a-zA-Z0-9]{5,}$";
        if (signUpDTO.getUsername().length() < 5 || !Pattern.matches(usernameRegexCheck, signUpDTO.getUsername())) {
            throw new BadRequestAlertException("Username min 5 characters", "User", "UsernameMin5CharactersAndOneChar");
        }
        String passwordRegex = "^(?=.*[A-Z])(?=.*[!@#$%^&*])[A-Za-z0-9!@#$%^&*]{8,}$";
        if (!Pattern.matches(passwordRegex, signUpDTO.getPassword())) {
            throw new BadRequestAlertException("Password weak", "User", "PasswordWeak");
        }
        User user = userRepository.findByUsernameIgnoreCase(signUpDTO.getUsername());
        if (Objects.nonNull(user)) {
            throw new BadRequestAlertException("Username exists", "User", "UsernameExists");
        } else {
            user = new User();
            user.setUsername(signUpDTO.getUsername());
            user.setPassword(signUpDTO.getPassword());

            // Set info default
            user.setAvatarUrl(HostConstant.SERVER_URL + UserInfoConstant.AVATAR_URL_DEFAULT);
            user.setBio(UserInfoConstant.BIO_DEFAULT.replace("{username}", user.getUsername()));
            user.setFullName(user.getUsername()); // Default full name = username

            create(user);
            genRoleUser(user);
            return new ResponseEntity<>(user, HttpStatus.OK);
        }
    }

    private void genRoleUser(User user) {
        Role role = roleRepository.findByName(traistorm.aoedeblogbe.constants.RoleConstant.ROLE_USER);
        if (Objects.nonNull(role)) {
            UserRole userRole = new UserRole();
            userRole.setRoleId(role.getId());
            userRole.setUserId(user.getId());
            userRoleService.create(userRole);
        }
    }

    public List<User> getAuthorCombobox() {
        return userRepository.getAuthorCombobox();
    }

    public Page<User> getUsers(Pageable pageable) {
        return userRepository.getUsers(pageable);
    }

    public void resetPassword(Long userId) {
        User user = userRepository.findById(userId).get();
        user.setPassword(BCrypt.hashpw(UserInfoConstant.PASSWORD_DEFAULT, BCrypt.gensalt(12)));
        userRepository.save(user);
    }

    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }

    public void inactiveUser(Long userId) {
        User user = userRepository.findById(userId).get();
        user.setActive(0);
        userRepository.save(user);
    }

    public void activeUser(Long userId) {
        User user = userRepository.findById(userId).get();
        user.setActive(1);
        userRepository.save(user);
    }
}

