package traistorm.aoedeblogbe.dtos;

import java.math.BigInteger;

public interface IUserRoleDTO {
    BigInteger getId();

    String getUsername();

    String getPassword();

    BigInteger getRoleId();

    String getName();
}
