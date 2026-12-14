package Application.Entities.Base;

import lombok.*;

import java.util.Date;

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
  private Date startDate;
  private Date endDate;
  private float allocationPercentage;

}
