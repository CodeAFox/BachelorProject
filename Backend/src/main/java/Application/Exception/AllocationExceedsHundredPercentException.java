package Application.Exception;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class AllocationExceedsHundredPercentException extends RuntimeException
{
  public AllocationExceedsHundredPercentException(String message)
  {
    super(entity == null || entity.isBlank() ? "Allocation percentage exceeds limit." : entity);
  }
}
