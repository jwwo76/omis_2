package omis.web;

import omis.domain.ScenarioException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class WebErrors {
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ScenarioException.class)
    public String showError(ScenarioException failure, Model model) {
        model.addAttribute("reason", failure.getMessage());
        return "error";
    }
}
