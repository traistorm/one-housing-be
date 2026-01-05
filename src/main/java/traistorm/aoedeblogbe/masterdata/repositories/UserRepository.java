package traistorm.aoedeblogbe.masterdata.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import traistorm.aoedeblogbe.core.CustomJpaRepository;
import traistorm.aoedeblogbe.dtos.IProfileDTO;
import traistorm.aoedeblogbe.dtos.IUserDataDTO;
import traistorm.aoedeblogbe.masterdata.models.User;
import traistorm.aoedeblogbe.sql.SQL_USER;

import java.util.List;
import java.util.Set;

@Repository
public interface UserRepository extends CustomJpaRepository<User, Long> {
    User findByUsername(String username);

    User findByUsernameIgnoreCase(String username);

    @Query(value = SQL_USER.GET_PROFILE, nativeQuery = true)
    IProfileDTO getProfile(Long userId, Long profileId, Long currentTime);

    @Query(value = SQL_USER.GET_PROFILE_BY_USERNAME, nativeQuery = true)
    IProfileDTO getProfileByUsername(Long userId, String username, Long currentTime);

    @Query(value = SQL_USER.GET_PROFILE_FROM_GUESS, nativeQuery = true)
    IProfileDTO getProfileFromGuess(Long profileId);

    @Query(value = SQL_USER.GET_PROFILE_BY_USERNAME_FROM_GUESS, nativeQuery = true)
    IProfileDTO getProfileByUsernameFromGuess(String username);

    @Query("Select u.avatarUrl from User u")
    List<String> findAllAvatarUrl();

    @Query("SELECT new User(u.id, u.fullName, u.username, u.avatarUrl, u.bio, u.email) " +
            "FROM User u WHERE u.id IN :authorIds")
    List<User> findAuthorByIdIn(Set<Long> authorIds);

    @Query("Select new User (u.id, u.fullName, u.username, u.avatarUrl) from User u " +
            "Left join UserRole ur ON u.id = ur.userId " +
            "left join Role r on r.id = ur.roleId WHERE r.name = 'ADMIN'")
    List<User> getAuthorCombobox();

    @Query("Select new User (u.id, u.fullName, u.username, u.avatarUrl, u.email, u.bio, u.active, r.name) from User u " +
            "left join UserRole ur on u.id = ur.userId " +
            "left join Role r on r.id = ur.roleId")
    Page<User> getUsers(Pageable pageable);
}
