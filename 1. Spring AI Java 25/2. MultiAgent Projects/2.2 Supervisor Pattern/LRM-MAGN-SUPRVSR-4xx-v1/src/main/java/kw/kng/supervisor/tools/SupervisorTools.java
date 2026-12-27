package kw.kng.supervisor.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import kw.kng.supervisor.agents.OrdersAgent;
import kw.kng.supervisor.agents.ProductsAgent;
import kw.kng.supervisor.agents.ReturnsAgent;


/*
 		 -> Here we are exposing our entire agents as a tool for the supervisor agent to use.
 */
@Component
public class SupervisorTools 
{
	// ##################################################################################################################################################
											// CONSTRUCTOR INJECTIONS
	
    private final OrdersAgent ordersAgent;
    private final ReturnsAgent returnsAgent;
    private final ProductsAgent productsAgent;


    public SupervisorTools(OrdersAgent ordersAgent, ReturnsAgent returnsAgent, ProductsAgent productsAgent) 
    {
        this.ordersAgent = ordersAgent;
        this.returnsAgent = returnsAgent;
        this.productsAgent = productsAgent;
    }
 // ##################################################################################################################################################
	
    // ##################################################################################################################################################
    									// AGENTS EXPOSED as TOOLS for the SUPERVISOR AGENT

    @Tool(description = "Ask the orders specialist about order status, tracking, shipping or delivery")
    public String askOrdersAgent(@ToolParam(description = "The question, including any order id") String question) 
    {
        return ordersAgent.orderAnswer(question);
    }


    @Tool(description = "Ask the returns specialist whether an item can be returned, or about refunds and cancellations")
    public String askReturnsAgent(@ToolParam(description = "The question, including any order id") String question) 
    {
        return returnsAgent.returnAnswer(question);
    }


    @Tool(description = "Ask the products specialist about product details, prices or stock")
    public String askProductsAgent(@ToolParam(description = "The question, including the product name") String question) 
    {
        return productsAgent.productAnswer(question);
    }
    // ##################################################################################################################################################

}

/*
============================================================
@Tool - Spring AI Tool Calling
============================================================
-> The @Tool annotation identifies a Java method as a tool that can be made available to the Large Language Model (LLM).

-> The description attribute provides instructions to the LLM about:
	What functionality the tool provides.
 	When the tool should be invoked.
	What information the tool retrieves or processes.

-> Based on the user's request and the available tool descriptions, the LLM decides whether to request the
execution of this tool.

IMPORTANT:

-> The LLM does not directly execute the Java method. Spring AI receives the tool-call request from the LLM
and executes the corresponding Java method.

-> The tool must be registered with the ChatClient or chat model before it becomes available to the LLM.

-> This allows the LLM to interact with external systems, databases, REST APIs and application business logic.

============================================================


============================================================
@ToolParam - Spring AI Tool Parameter
============================================================
-> The @ToolParam annotation provides descriptive metadata about the input parameter expected by an AI-callable tool.
-> The description attribute helps the LLM understand:
	What input parameter is expected by the tool.
	What the parameter represents.
	What value should be extracted from the user's message.
	What argument should be provided during tool invocation.

-> Spring AI uses this metadata, along with the Java parameter name and data type, to generate the tool's input schema.

-> Example:
	User Message: "What is the delivery status of my order O-1001?"

-> Argument extracted by the LLM:
		orderId = "O-1001"

-> Java method executed by Spring AI:
		lookupOrder("O-1001");

IMPORTANT:

-> The @ToolParam annotation is optional but recommended because meaningful parameter descriptions help the LLM
generate appropriate tool-call arguments.

-> By default, the parameter is considered required. However, this annotation does not replace Java input
validation or business-level security checks.

============================================================


*/




