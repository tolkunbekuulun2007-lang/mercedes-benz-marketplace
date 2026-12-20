package edu.university.mercedes.assistant.web;
import edu.university.mercedes.assistant.application.AssistantService;import jakarta.validation.Valid;import org.springframework.http.HttpStatus;import org.springframework.http.ProblemDetail;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/assistant") public class AssistantController{
 private final AssistantService assistant;public AssistantController(AssistantService assistant){this.assistant=assistant;}
 @PostMapping("/messages") public AssistantResponse ask(@Valid @RequestBody AssistantRequest request){return new AssistantResponse(assistant.reply(request.turns(), request.message(), request.pageContext()));}
 @ExceptionHandler(IllegalStateException.class) @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE) ProblemDetail unavailable(IllegalStateException ex){return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,ex.getMessage());}
}
