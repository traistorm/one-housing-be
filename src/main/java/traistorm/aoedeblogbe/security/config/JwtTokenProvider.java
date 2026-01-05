package traistorm.aoedeblogbe.security.config;

import io.jsonwebtoken.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import traistorm.aoedeblogbe.constants.JwtConstant;
import traistorm.aoedeblogbe.security.models.CustomUserDetail;

import java.io.IOException;
import java.util.Date;


@Component
public class JwtTokenProvider {
    // Đoạn JWT_SECRET này là bí mật, chỉ có phía server biết
    private final String JWT_SECRET = "traistorm";
    private static final Logger logger = LogManager.getLogger(JwtTokenProvider.class);

    //Thời gian có hiệu lực của chuỗi jwt

    // Tạo ra jwt từ thông tin user
    public String generateToken(CustomUserDetail userDetails) {
        //System.out.println("generate");
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + JwtConstant.JWT_EXPIRATION);
//        System.out.println(now.getTime());
//        System.out.println(expiryDate.getTime());
        // Tạo chuỗi json web token từ id của user.
        return Jwts.builder()
                .setSubject(Long.toString(userDetails.getUserAndRole().getUser().getId()))
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, JWT_SECRET)
                .compact();
    }

    // Lấy thông tin user từ jwt
    public Long getUserIdFromJWT(String token) {
        //System.out.println("get id");
        Claims claims = Jwts.parser()
                .setSigningKey(JWT_SECRET)
                .parseClaimsJws(token)
                .getBody();

        return Long.parseLong(claims.getSubject());
    }

    public boolean validateToken(String authToken) throws IOException {
        //System.out.println("validate");
        try {
            authToken = authToken.replace("Bearer ", "");
            Jwts.parser().setSigningKey(JWT_SECRET).parseClaimsJws(authToken).getBody();;
            // logger.info("JWT token is good!");
            return true;
        } catch (MalformedJwtException ex) {
            //System.out.println("Check");
            logger.error("Invalid JWT token");
        } catch (ExpiredJwtException ex) {
            logger.error("Expired JWT token");
        } catch (UnsupportedJwtException ex) {

            System.out.println("Unsupported JWT token");
        } catch (IllegalArgumentException ex) {
            logger.error("JWT claims string is empty.");
        }
        catch (SignatureException ex) {
            logger.error("JWT signature does not match locally computed signature");
        }
        return false;
    }
}