package traistorm.aoedeblogbe.dtos;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ImageUploadedDTO {
    String fileName;

    String imageType; // "Thumbnail" hoặc "Blogs"

    boolean isUsed;

    String imageUrl; // Url
}
