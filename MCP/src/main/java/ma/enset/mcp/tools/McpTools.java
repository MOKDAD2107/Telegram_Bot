package ma.enset.mcp.tools;

import org.springaicommunity.mcp.annotation.McpArg;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
public class McpTools {
    @McpTool(name = "getEmployee",description = "Get information about a given employee")
    public Employee employee(@McpArg(description = "The employee name") String name){
        return new Employee(name,13000,5);
    }
    @McpTool(name = "getAllEmployees",description = "get all Employees")
    public List<Employee> getAllemployees(){
        return List.of(
                new Employee("Mohamed",12500,3),
                new Employee("Amine",10000,4),
                new Employee("Reda",11500,4)
        );
    }
}
record Employee(String name,double salary, int seniority){}


