package kw.kng.shopDummy.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import kw.kng.shopDummy.data.ShopDummyData;

@Component
public class OrderTools 
{
	// ##################################################################################################################################################
											// CONSTRUCTOR INJECTIONS
    private final ShopDummyData shopDummyData;

    public OrderTools(ShopDummyData shopDummyData)
    {
        this.shopDummyData = shopDummyData;
    }
    // ##################################################################################################################################################

    // ##################################################################################################################################################
    @Tool(description = "Look up an order by its ID, for example O-1001. Returns the customer, product, price, status and delivery date.")
    public String lookupOrder(@ToolParam(description = "The order ID, for example O-1001") String orderId) 
    {
        return shopDummyData.findOrder(orderId)
                			.map(order -> "Order %s: customer %s, %s, $%.2f, status %s, delivered on %s".formatted(
                																						order.id(),
                																						order.customerId(),
                																						order.product(),
                																						order.price(),
                																						order.status(),
                																						order.deliveredOn() == null ? "not delivered yet" : order.deliveredOn()
                																					  )
                				)
                			.orElse("No order found with ID " + orderId);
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





















