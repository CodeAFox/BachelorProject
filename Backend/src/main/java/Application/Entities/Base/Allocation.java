package Application.Entities.Base;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class Allocation
{
  private int employeeId;
  private int projectId;
  private int allocationId;
  private LocalDate startDate;
  private LocalDate endDate;
  private int allocationPercentage;

}
