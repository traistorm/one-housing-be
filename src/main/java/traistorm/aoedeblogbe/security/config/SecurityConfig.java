package traistorm.aoedeblogbe.security.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.BeanIds;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import traistorm.aoedeblogbe.security.services.UserDetailService;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    @Value("${allowed-origins}")
    private List<String> domainsAllow;

    @Autowired
    UserDetailService userDetailService;

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

    @Bean(BeanIds.AUTHENTICATION_MANAGER)
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        // Get AuthenticationManager bean
        return super.authenticationManagerBean();
    }
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception{
        auth.userDetailsService(userDetailService).passwordEncoder(passwordEncoder());
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception{
        http.cors().and()
                .authorizeRequests()
                .antMatchers(HttpMethod.OPTIONS).permitAll(); //Permits your preflight request
        http

                .authorizeRequests()
                .antMatchers("/api/user/login").permitAll() // Cho phép tất cả mọi người truy cập vào địa chỉ này
                .antMatchers("/api/user/check-login").permitAll() // Cho phép tất cả mọi người truy cập vào địa chỉ này
                .antMatchers("/api/user/sign-up").permitAll() // Cho phép tất cả mọi người truy cập vào địa chỉ này
                .antMatchers("/api/user/test").permitAll() // Test thong API
                .antMatchers("/api/post/get-post").permitAll() // Bo xac thuc API lay Post
                .antMatchers("/api/visit/count-visit").permitAll() // Bo xac thuc API count visit
                .antMatchers("/api/post/get-post-by-title").permitAll() // Bo xac thuc API lay Post
                .antMatchers("/api/post/get-post-suggest").permitAll() // Bo xac thuc API lay Post
                .antMatchers("/api/user/get-profile-by-username").permitAll() // Bo xac thuc API lay Author
                .antMatchers("/api/user/get-profile").permitAll() //
                .antMatchers("/api/comment/get-post-comments").permitAll()
                .antMatchers("/api/post/get-category-combobox").permitAll()
                .antMatchers("/api/post/get-all-posts").permitAll()
                .antMatchers("/api/user/get-author-combobox").permitAll()
                .antMatchers("/api/file/images/**").permitAll() //
                .antMatchers("/api/file/upload-file").permitAll() //
                .antMatchers("/api/file/musics/get-musics").permitAll() //
                .antMatchers("/api/file/mods/get-ai-mods").permitAll() //
                .antMatchers("/api/file/download-file").permitAll() //
                .antMatchers("/api/geo-ip/check-ip").permitAll() //
                .antMatchers("/api/contact").permitAll() //
                .antMatchers("/api/twitch-chanel/get-all-twitch-chanel").permitAll() //
                //.antMatchers("/api/user/get-user-role").hasRole("ADMIN")
                .anyRequest().authenticated() // Tất cả các request khác đều cần phải xác thực mới được truy cập
                .and().httpBasic().and().csrf().disable();

        // Thêm một lớp Filter kiểm tra jwt
        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class); // Thêm một lớp filter
        http
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS); // Tắt việc lưu Authentication vào session
    }

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true); // Cho phép gửi cookie qua CORS
        config.setAllowedOriginPatterns(domainsAllow);
        config.addAllowedHeader("*"); // Chấp nhận tất cả các header
        config.addAllowedMethod("*"); // Chấp nhận tất cả các method (GET, POST, PUT, DELETE, v.v.)
        source.registerCorsConfiguration("/**", config);
        logger.info("Domains allow {}", domainsAllow);
        return new CorsFilter(source);
    }

    @Override
    public void configure(WebSecurity web) throws Exception {
        StrictHttpFirewall firewall = new StrictHttpFirewall();
        firewall.setAllowUrlEncodedDoubleSlash(true);
        //configure the firewall instance....
        web.httpFirewall(firewall);
    }
}