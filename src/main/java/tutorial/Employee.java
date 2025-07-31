package tutorial;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Employee {
    private int id;
    private String name;
}
