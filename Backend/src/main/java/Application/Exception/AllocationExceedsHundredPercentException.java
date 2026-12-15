package Application.Exception;

public class AllocationExceedsHundredPercentException extends RuntimeException
{
  public AllocationExceedsHundredPercentException(String entity)
  {
    super(entity == null || entity.isBlank() ? "Allocation percentage exceeds limit." : entity);
  }
}
