package pl.edu.agh.to.travelagency.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.edu.agh.to.travelagency.dto.UserDto;
import pl.edu.agh.to.travelagency.model.ServiceProvider;
import pl.edu.agh.to.travelagency.security.CurrentUser;
import pl.edu.agh.to.travelagency.security.UserRole;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("api/session")
public class SessionController {

    // kim jest aktualny użytkownik (wg nagłówków); bez nagłówków = biuro
    @GetMapping
    public UserDto currentUser(HttpServletRequest request) {
        return toDto(CurrentUser.of(request));
    }

    // lista użytkowników do wyboru w przełączniku
    @GetMapping("users")
    public List<UserDto> availableUsers() {
        List<UserDto> users = new ArrayList<>();
        users.add(toDto(CurrentUser.OFFICE));
        users.add(toDto(new CurrentUser(UserRole.ACCOUNTING, null)));
        for (ServiceProvider provider : ServiceProvider.values()) {
            users.add(toDto(new CurrentUser(UserRole.PROVIDER, provider)));
        }
        return users;
    }

    private static UserDto toDto(CurrentUser user) {
        return new UserDto(user.role(), user.provider(), user.displayName(), user.canEdit());
    }
}
