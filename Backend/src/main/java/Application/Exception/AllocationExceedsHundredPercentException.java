package Application.Exception;

public class AllocationExceedsHundredPercentException extends RuntimeException
{
  public AllocationExceedsHundredPercentException(String entity)
  {
    super("Allocation percentage exceeds limit.");
  }
}
