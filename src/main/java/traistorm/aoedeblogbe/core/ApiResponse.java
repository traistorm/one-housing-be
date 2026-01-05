package traistorm.aoedeblogbe.core;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import traistorm.aoedeblogbe.constants.ApiConstant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApiResponse {
    Integer code = ApiConstant.SUCCESS_CODE;
    String message = ApiConstant.SUCCESS_MESSAGE;
    Object data;
}
