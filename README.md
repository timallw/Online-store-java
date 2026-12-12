# Online Store / Inventory (Topic A5)

Console Java application for the SFT6207 OOP project.
A customer browses and searches products, fills a cart, uses a promo code and places an order.
An admin adds products, restocks, sees low-stock alerts, orders and a sales report.
Data is saved in files, so it is still there after a restart.

## Requirements
* JDK 17 or newer
* Visual Studio Code + "Extension Pack for Java"

## How to run
1. Open the project folder in VS Code (`File -> Open Folder`).
2. Open `src/store/app/Main.java` and click **Run** above `main` (or press `F5`).
3. Without VS Code: `run.bat` (Windows) or `./run.sh`.

On the first run, the folder `data/` is created with 8 sample products.
Demo admin PIN: `1234`. Demo promo codes: `SAVE10`, `SAVE20`.

## Menu
| Item | What it does |
| --- | --- |
| Show products | Sorted by name, price or stock; shows categories |
| Search | By name or category |
| Cart | Add, view, remove; stock is checked |
| Promo code | Discount strategy: 10% or 20% off |
| Checkout | Applies discount and tax, reduces stock, saves the order |
| Admin | Add product, restock, low-stock alerts, sales report, all orders |

## Structure
```
src/store/
  app/         Main
  model/       Storable (interface), Product (abstract) -> Electronics (abstract) -> Smartphone,
               Clothing, Food, ProductFactory, Cart, CartItem, Order
  strategy/    DiscountStrategy (interface), NoDiscount, PercentageDiscount
  repository/  Repository<T> (interface), FileRepository<T>
  service/     StoreService
  exception/   OutOfStockException, ProductNotFoundException, DataStorageException
  ui/          ConsoleUI
docs/          UML class diagram (PNG, PDF, PlantUML source)
```

## OOP concepts used
* **Encapsulation:** private fields, setters with validation (`Product`).
* **Inheritance:** `Product -> Electronics -> Smartphone` (3 levels), `Clothing`, `Food`.
* **Polymorphism:** `getTaxRate()`, `getDetails()` and `isAvailableForSale()` are overridden; the cart and service work with `Product`.
* **Abstraction:** abstract classes `Product`, `Electronics`; interfaces `Storable`, `DiscountStrategy`, `Repository<T>`.
* **Exceptions:** 3 custom exceptions, try/catch, try-with-resources, input never crashes the program.
* **Collections and generics:** `List`, `Set` (categories), `Map` (cart, order items); `Repository<T>` / `FileRepository<T>`; `Comparable` (by name) and `Comparator` (price, stock).
* **File I/O:** `Path`, `Files`, `BufferedReader/Writer`; broken lines are skipped with a warning.
* **Streams and lambdas:** search, low-stock list, categories, order totals, sales report (`StoreService`).
* **Patterns:** Strategy (discounts), Factory (`ProductFactory`).

## Screenshots
(Add screenshots of the menu, an order and the sales report here.)
