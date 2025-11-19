import java.util.*;

public class InventoryManager
{
    private final ArrayList<Product> productList;
    private final Stack<Action> actionStack;
    private int ID = 1001;

    public InventoryManager()
    {
        productList = new ArrayList<>();
        actionStack = new Stack<>();
    }

    // GET PRODUCT LIST FOR INVENTORY APP

    public List<Product> getProductList() {
        return productList;
    }

    // ADD PRODUCT TO PRODUCT LIST

    public void addProduct(String name, String category, double price, int quantity)
    {
        Product p = new Product(ID++, name, category, price, quantity);
        productList.add(p);
        actionStack.push(new Action(ActionType.ADD, null, p));
        System.out.println("Product added into inventory successfully.");
    }

    // DELETE PRODUCT

    public void deleteByProductID(int id)
    {
        for(int i = 0;i < productList.size();i++)
        {
            if(productList.get(i).id == id)
            {
                Product removed = productList.remove(i);
                actionStack.push(new Action(ActionType.DELETE, removed, null));
                System.out.println("Product removed from inventory successfully.");
                return;
            }
        }
        System.out.println("Product not found.");
    }

    // UPDATE PRODUCT DETAILS

    public void updateProduct(String key, String newName, String newCategory, Double newPrice, int newQuantity)
    {
        for(Product p: productList)
        {
            if(String.valueOf(p.id).equalsIgnoreCase(key) || p.name.equalsIgnoreCase(key))
            {
                Product before = new Product(p.id, p.name, p.category, p.price, p.quantity);
                p.name = newName;
                p.category = newCategory;
                p.price = newPrice;
                p.quantity = newQuantity;
                actionStack.push(new Action(ActionType.UPDATE, before, p));
                System.out.println("Product updated.");
                return;
            }
        }
        System.out.println("Product not found.");
    }

    // DISPLAY PRODUCT LIST

    public void displayAll()
    {
        if(productList.isEmpty())
        {
            System.out.println("Inventory is empty.");
        }
        else
        {
            System.out.println("\n-------List of Products-------");
            for(Product p: productList)
            {
                System.out.println(p);
            }
        }
    }

    // SEARCHING FOR A PRODUCT

    public void searchProduct(String key)
    {
        boolean found = false;
        for(Product p: productList)
        {
            if(String.valueOf(p.id).equalsIgnoreCase(key) || p.name.equalsIgnoreCase(key))
            {
                System.out.println("Product found: "+ p);
                found = true;
            }
        }
        if(!found)
        {
            System.out.println("No matching products found.");
        }
    }

    // SORTING PRODUCT LIST BASED ON ID, NAME OR PRICE

    Product cloneProduct(Product p) {
        return new Product(p.id, p.name, p.category, p.price, p.quantity);
    }

    public void resetSortByID()
    {
        ArrayList<Product> snapshot = new ArrayList<>();
        for(Product p : productList)
        {
            snapshot.add(cloneProduct(p));
        }
        actionStack.push(new Action(ActionType.SORT, snapshot));

        productList.sort(Comparator.comparingInt(p -> p.id));
        System.out.println("Product list reset to default (by ID).");
    }

    public void sortByName()
    {
        ArrayList<Product> snapshot = new ArrayList<>();
        for(Product p: productList)
        {
            snapshot.add(cloneProduct(p));
        }
        actionStack.push(new Action(ActionType.SORT,snapshot));

        productList.sort(Comparator.comparing(p -> p.name.toLowerCase()));
        System.out.println("Sorted by name.");
    }

    public void sortByPrice()
    {
        ArrayList<Product> snapshot = new ArrayList<>();
        for(Product p: productList)
        {
            snapshot.add(cloneProduct(p));
        }
        actionStack.push(new Action(ActionType.SORT,snapshot));
        productList.sort(Comparator.comparingDouble(p -> p.price));
        System.out.println("Sorted by price.");
    }

    // CHECK LOW STOCK

    public void checkLowStock(int threshold)
    {
        boolean found = false;
        for(Product p: productList)
        {
            if(p.quantity <threshold)
            {
                System.out.println("Low Stock: " + p);
                found = true;
            }
        }

        if(!found)
        {
            System.out.println("All products have sufficient stock.");
        }
    }

    // UNDO OPERATION

    public boolean undo()
    {
        if(actionStack.isEmpty())
        {
            System.out.println("Nothing to undo.");
            return false;
        }

        Action last = actionStack.pop();
        switch(last.type)
        {
            case ADD:
                productList.removeIf(p -> p.id == last.productAfter.id);
                System.out.println("Undo ADD: Product removed.");
                break;

            case DELETE:
                productList.add(last.productBefore);
                System.out.println("Undo DELETE: Product restored.");
                break;

            case UPDATE:
                for(Product p: productList)
                {
                    if(p.id == last.productBefore.id)
                    {
                        p.name = last.productBefore.name;
                        p.category = last.productBefore.category;
                        p.price = last.productBefore.price;
                        p.quantity = last.productBefore.quantity;
                        System.out.println("Undo UPDATE: Product reverted.");
                        break;
                    }
                }
                break;

            case SORT:
                productList.clear();
                productList.addAll(last.previousStateOfList);
                System.out.println("Undo SORT: Restored previous order.");
                break;

            default:
                System.out.println("Unknown action type.");
                return false;
        }
        return true;
    }
}
