public class Product
{
    int id;
    String name;
    String category;
    double price;
    int quantity;
    public Product(int i, String n, String c, double p, int q)
    {
        id = i;
        name = n;
        category = c;
        price = p;
        quantity = q;
    }

    @Override
    public String toString() {
        return "Product ID=" + id + ", Name=" + name + ", Category=" + category +
                ", Price=" + price + ", Quantity=" + quantity + ".";
    }
}
