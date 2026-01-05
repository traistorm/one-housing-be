package traistorm.aoedeblogbe.masterdata.endpoints;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import traistorm.aoedeblogbe.core.CrudApiEndpoint;
import traistorm.aoedeblogbe.dtos.IProfileDTO;
import traistorm.aoedeblogbe.dtos.IUserDataDTO;
import traistorm.aoedeblogbe.dtos.SignUpDTO;
import traistorm.aoedeblogbe.dtos.UploadImageProfileDTO;
import traistorm.aoedeblogbe.masterdata.models.User;
import traistorm.aoedeblogbe.masterdata.repositories.UserRepository;
import traistorm.aoedeblogbe.masterdata.services.UserService;
import traistorm.aoedeblogbe.security.config.JwtTokenProvider;
import traistorm.aoedeblogbe.security.models.CustomUserDetail;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/user")
@CrossOrigin("*")
public class UserEndpoint extends CrudApiEndpoint<User, Long> {
    Logger logger = LoggerFactory.getLogger(UserEndpoint.class);

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    @Lazy
    UserService userService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    public UserEndpoint(UserService service) {
        super(service);
    }

    @PostMapping("/get-user-role")
    public ResponseEntity<Map<String, List<String>>> getRole() {
        return userService.getUserRole();
    }
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam(name = "username", required = false) String username,
                                        @RequestParam(name = "password", required = false) String password) {
        logger.info("Call API login for username {}", username);
        return userService.login(username, password);
    }

    @PostMapping("/sign-up")
    public ResponseEntity<User> signUp(@RequestBody SignUpDTO signUpDTO) {
        logger.info("Call API sign up for username {}", signUpDTO.getUsername());
        return userService.signUp(signUpDTO);
    }

    /**
     * Validate login from token
     *
     */

    @PostMapping("/check-login")
    public ResponseEntity<String> checkLogin(@RequestParam(name = "token", required = false) String token) throws IOException {
        return userService.checkLogin(token);
    }

    /**
     * Update active for user
     *
     */

    @PostMapping("/update-active")
    public ResponseEntity<String> updateActive(@AuthenticationPrincipal CustomUserDetail customUserDetail) throws IOException {
        logger.info("Call API update active for user {}", customUserDetail.getUser().getId());
        return userService.updateActive(customUserDetail.getUser().getId());
    }

    @PostMapping("/change-password")
    public void changePassword(@AuthenticationPrincipal CustomUserDetail customUserDetail,
                                                 @RequestParam("currentPassword") String currentPassword,
                                                 @RequestParam("newPassword") String newPassword,
                                                 @RequestParam("newPasswordRe") String newPasswordRe) {
        logger.info("Call API change password for user {}", customUserDetail.getUser().getUsername());
        userService.changePassword(currentPassword, newPassword, newPasswordRe, customUserDetail);
    }

    @PostMapping("/update-information")
    public void updateInformation(@AuthenticationPrincipal CustomUserDetail customUserDetail,
                                  @RequestBody User user) {
        logger.info("Call API update information for user {}", customUserDetail.getUser().getUsername());
        userService.updateInformation(user, customUserDetail);
    }

    @PostMapping("/update-avatar")
    public void updateAvatar(@AuthenticationPrincipal CustomUserDetail customUserDetail,
                             @RequestBody User user) {
        logger.info("Call API update avatar for user {}", customUserDetail.getUser().getUsername());
        userService.updateAvatar(user, customUserDetail);
    }

    @PostMapping("/upload-image-profile")
    public ResponseEntity<UploadImageProfileDTO> uploadImage(@AuthenticationPrincipal CustomUserDetail customUserDetail,
                                                             @RequestParam("image") MultipartFile imageFile) {
        return userService.uploadImageProfile(imageFile, customUserDetail);
    }

    @GetMapping("/get-profile")
    public ResponseEntity<IProfileDTO> getProfile(@AuthenticationPrincipal CustomUserDetail customUserDetail,
                                                  @RequestParam(name = "profileId") Long profileId) {
        if (Objects.nonNull(customUserDetail)) {
            logger.info("Call API get profile Id {} from userId {}", profileId, customUserDetail.getUser().getId());
            return userService.getProfile(customUserDetail.getUser().getId(), profileId);
        } else {
            logger.info("Call API get profile Id {} from guess", profileId);
            return userService.getProfile(null, profileId);
        }
    }

    @GetMapping("/get-profile-by-username")
    public ResponseEntity<IProfileDTO> getProfileByUsername(@AuthenticationPrincipal CustomUserDetail customUserDetail,
                                                            @RequestParam(name = "username") String username) {
        if (Objects.nonNull(customUserDetail)) {
            logger.info("Call API get profile username {} from userId {}", username, customUserDetail.getUser().getId());
            return userService.getProfileByUsername(customUserDetail.getUser().getId(), username);
        } else {
            logger.info("Call API get profile username {} from guess", username);
            return userService.getProfileByUsername(null, username);
        }
    }

    @GetMapping("/get-author-combobox")
    public ResponseEntity<List<User>> getAuthorCombobox() {
        return new ResponseEntity<>(userService.getAuthorCombobox(), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @GetMapping("/get-users")
    public ResponseEntity<Page<User>> getUsers(@RequestParam Integer page,
                                               @RequestParam Integer size) {
        return new ResponseEntity<>(userService.getUsers(PageRequest.of(page, size)), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @DeleteMapping("/delete-user")
    public void deleteUser(@RequestParam("userId") Long userId) {
        userService.deleteUser(userId);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @PostMapping("reset-password")
    public void resetPassword(@RequestParam("userId") Long userId) {
        userService.resetPassword(userId);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @PostMapping("inactive-user")
    public void inactiveUser(@RequestParam("userId") Long userId) {
        userService.inactiveUser(userId);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @PostMapping("active-user")
    public void activeUser(@RequestParam("userId") Long userId) {
        userService.activeUser(userId);
    }
}
