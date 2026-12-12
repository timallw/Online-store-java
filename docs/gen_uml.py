"""Generates the UML diagram (PNG, PDF) with Graphviz and a PlantUML source file."""
import subprocess

C = {}
def add(name, kind, pkg, fields=(), methods=()):
    C[name] = (kind, pkg, list(fields), list(methods))

add("Storable", "interface", "model", [], ["+ getId(): String", "+ toCsv(): String"])
add("Product", "abstract", "model",
    ["- id: String", "- name: String", "- price: double", "- stock: int", "+ LOW_STOCK_LIMIT: int {static, final}"],
    ["+ getCategory(): String {abstract}", "+ getTaxRate(): double {abstract}", "# getDetails(): String {abstract}",
     "# extraCsv(): String {abstract}", "+ isAvailableForSale(): boolean", "+ isLowStock(): boolean",
     "+ addStock(q: int): void", "+ removeStock(q: int): void", "+ compareTo(o: Product): int", "+ toCsv(): String"])
add("Electronics", "abstract", "model", ["- brand: String", "- warrantyMonths: int"],
    ["+ getCategory(): String", "+ getTaxRate(): double", "# getDetails(): String", "# extraCsv(): String"])
add("Smartphone", "class", "model", ["- storageGb: int"], ["+ getStorageGb(): int", "# getDetails(): String", "# extraCsv(): String"])
add("Clothing", "class", "model", ["- size: String"], ["+ getCategory(): String", "+ getTaxRate(): double"])
add("Food", "class", "model", ["- expiryDate: LocalDate"],
    ["+ isExpired(): boolean", "+ isAvailableForSale(): boolean", "+ getCategory(): String", "+ getTaxRate(): double"])
add("ProductFactory", "class", "model", [], ["+ fromCsv(line: String): Product {static}"])
add("CartItem", "class", "model", ["- product: Product", "- quantity: int"], ["+ getLineTotal(): double", "+ addQuantity(n: int): void"])
add("Cart", "class", "model", ["- items: Map<String, CartItem>"],
    ["+ addItem(p: Product, q: int): void", "+ removeItem(id: String): boolean", "+ getSubtotal(): double", "+ clear(): void"])
add("Order", "class", "model",
    ["- id: String", "- customerName: String", "- createdAt: LocalDateTime", "- items: Map<String, Integer>",
     "- discountName: String", "- subtotal: double", "- discount: double", "- tax: double"],
    ["+ getTotal(): double", "+ toCsv(): String", "+ fromCsv(line: String): Order {static}"])

add("DiscountStrategy", "interface", "strategy", [], ["+ calculateDiscount(subtotal: double): double", "+ getName(): String"])
add("NoDiscount", "class", "strategy")
add("PercentageDiscount", "class", "strategy", ["- percent: int"])

add("Repository<T>", "interface", "repository", [],
    ["+ add(item: T): void", "+ findById(id: String): Optional<T>", "+ findAll(): List<T>", "+ load(): void", "+ save(): void"])
add("FileRepository<T>", "class", "repository",
    ["- items: Map<String, T>", "- file: Path", "- parser: Function<String, T>"], ["+ load(): void", "+ save(): void"])

add("StoreService", "class", "service",
    ["- products: Repository<Product>", "- orders: Repository<Order>"],
    ["+ addProduct(p: Product): void", "+ restock(id: String, q: int): void", "+ search(keyword: String): List<Product>",
     "+ getLowStockProducts(): List<Product>", "+ getCategories(): Set<String>",
     "+ getDiscountByCode(code: String): DiscountStrategy",
     "+ checkout(name: String, cart: Cart, d: DiscountStrategy): Order", "+ buildSalesReport(): String"])

add("ConsoleUI", "class", "ui", ["- cart: Cart", "- discount: DiscountStrategy", "- customerName: String"],
    ["+ start(): void", "- mainMenu(): void", "- checkout(): void", "- adminPanel(): void"])
add("Main", "class", "app", [], ["+ main(args: String[]): void {static}"])

add("Exception", "class", "java.lang")
add("OutOfStockException", "class", "exception")
add("ProductNotFoundException", "class", "exception")
add("DataStorageException", "class", "exception")

R = []
def rel(a, b, t, tl="", hl=""): R.append((a, b, t, tl, hl))
rel("Electronics", "Product", "ext"); rel("Clothing", "Product", "ext"); rel("Food", "Product", "ext")
rel("Smartphone", "Electronics", "ext")
rel("Product", "Storable", "impl"); rel("Order", "Storable", "impl")
rel("NoDiscount", "DiscountStrategy", "impl"); rel("PercentageDiscount", "DiscountStrategy", "impl")
rel("FileRepository<T>", "Repository<T>", "impl")
for e in ["OutOfStockException", "ProductNotFoundException", "DataStorageException"]: rel(e, "Exception", "ext")
rel("Cart", "CartItem", "comp", "1", "0..*")
rel("CartItem", "Product", "assoc", "*", "1")
rel("StoreService", "Repository<T>", "agg", "1", "2")
rel("ConsoleUI", "StoreService", "assoc", "1", "1")
rel("ConsoleUI", "Cart", "comp", "1", "1")
rel("ConsoleUI", "DiscountStrategy", "assoc", "1", "1")
rel("StoreService", "DiscountStrategy", "dep")
rel("StoreService", "Order", "dep")
rel("ProductFactory", "Product", "dep")
rel("Main", "ConsoleUI", "dep")
rel("Main", "FileRepository<T>", "dep")

def esc(s): return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
COL = {"interface": "#E8F4FD", "abstract": "#FFF4D6", "class": "#FFFFFF"}
def node(name):
    kind, pkg, f, m = C[name]
    st = {"interface": "&laquo;interface&raquo;", "abstract": "&laquo;abstract&raquo;"}.get(kind, "")
    title = f"<i>{esc(name)}</i>" if kind != "class" else f"<b>{esc(name)}</b>"
    head = (st + "<br/>" if st else "") + title
    def blk(l): return "<br align=\"left\"/>".join(esc(x) for x in l) + "<br align=\"left\"/>" if l else " "
    return (f'"{name}" [shape=plain, label=<<table border="1" cellborder="0" cellspacing="0" cellpadding="3" bgcolor="{COL[kind]}">'
            f'<tr><td>{head}</td></tr><hr/><tr><td align="left">{blk(f)}</td></tr><hr/><tr><td align="left">{blk(m)}</td></tr></table>>];')
dot = ['digraph UML {', 'rankdir=BT; nodesep=0.5; ranksep=0.9;',
       'node [fontname="Helvetica", fontsize=10]; edge [fontname="Helvetica", fontsize=9];']
pk = {}
for n, (k, p, f, m) in C.items(): pk.setdefault(p, []).append(n)
for p, ns in pk.items():
    dot.append(f'subgraph "cluster_{p}" {{ label="package {p}"; fontname="Helvetica-Bold"; fontsize=14; style="rounded,dashed"; color="#888888";')
    dot += [node(n) for n in ns]; dot.append('}')
A = {"ext": 'arrowhead=empty', "impl": 'arrowhead=empty, style=dashed',
     "comp": 'dir=both, arrowtail=diamond, arrowhead=none', "agg": 'dir=both, arrowtail=odiamond, arrowhead=none',
     "assoc": 'arrowhead=vee', "dep": 'arrowhead=vee, style=dashed'}
for a, b, t, tl, hl in R:
    lab = (f', taillabel="{tl}"' if tl else '') + (f', headlabel="{hl}"' if hl else '')
    dot.append(f'"{a}" -> "{b}" [{A[t]}{lab}, labeldistance=1.6];')
dot.append('}')
open("uml.dot", "w").write("\n".join(dot))
subprocess.run(["dot", "-Tpng", "-Gdpi=120", "uml.dot", "-o", "uml-class-diagram.png"], check=True)
subprocess.run(["dot", "-Tpdf", "uml.dot", "-o", "uml-class-diagram.pdf"], check=True)

pu = ["@startuml", "skinparam classAttributeIconSize 0", ""]
for p, ns in pk.items():
    pu.append(f'package "{p}" {{')
    for n in ns:
        kind, _, f, m = C[n]
        kw = {"interface": "interface", "abstract": "abstract class", "class": "class"}[kind]
        pu.append(f"  {kw} {n.replace('<T>', '')}{' <T>' if '<T>' in n else ''} {{")
        pu += [f"    {x}" for x in f + m]; pu.append("  }")
    pu.append("}")
ar = {"ext": "--|>", "impl": "..|>", "comp": "*--", "agg": "o--", "assoc": "-->", "dep": "..>"}
for a, b, t, tl, hl in R:
    a2, b2 = a.replace("<T>", ""), b.replace("<T>", "")
    if t in ("comp", "agg", "assoc"):
        pu.append(f'{a2} "{tl}" {ar[t]} "{hl}" {b2}')
    else:
        pu.append(f"{a2} {ar[t]} {b2}")
pu.append("@enduml")
open("uml-class-diagram.puml", "w").write("\n".join(pu))
