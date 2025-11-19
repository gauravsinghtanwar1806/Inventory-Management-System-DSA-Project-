import java.util.*;

public class Action
{
    ActionType type;
    Product productBefore;
    Product productAfter;
    ArrayList<Product> previousStateOfList;

    public Action(ActionType type, Product before, Product after)
    {
        this.type = type;
        this.productBefore = before;
        this.productAfter = after;
        this.previousStateOfList = null;
    }

    public Action(ActionType type, ArrayList<Product> previousState)
    {
        this.type = type;
        this.previousStateOfList = previousState;
    }
}
