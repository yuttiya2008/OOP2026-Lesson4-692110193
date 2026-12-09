# Lab 3 — Packages and import

This lab comes after Lab 2 (static). It practises **Lesson 4: Packages and import**.

All the shop code in `src/` is **already finished** (from Lab 1 and Lab 2). It is all in one folder, in the *default package* (no `package` line). You do **not** write new logic. You **move** the classes into 3 packages, then fix the `package` lines, the `import` lines and `public`, until the program runs with its full name.

## The golden rule of this lab

> **The package line must match the folder. One dot = one folder.**
> **Move files with Refactor → Move, not by dragging.**

## Where every class goes

Before (now):

```
src/
├── Product.java
├── Shop.java
├── Date.java
├── PriceUtil.java
├── StoreReport.java
└── Main.java
```

After (when you are done):

```
src/
└── com/campus/shop/
    ├── model/
    │   ├── Product.java     package com.campus.shop.model;
    │   ├── Shop.java        package com.campus.shop.model;
    │   └── Date.java        package com.campus.shop.model;
    ├── util/
    │   └── PriceUtil.java   package com.campus.shop.util;
    └── app/
        ├── StoreReport.java package com.campus.shop.app;
        └── Main.java        package com.campus.shop.app;
```

`com.campus.shop.model` → folder `com/campus/shop/model/`. One dot = one folder.

## How to work

1. Do the tasks **one at a time, in order**.
2. After each change, run the checklist:

   ```bash
   ./scripts/run-all.sh
   ```

   It shows the checks that fail (`[ ]`). Use `./scripts/run-all.sh -v` to see every check (`[x]` and `[ ]`).

3. Commit and push often:

   ```bash
   git add -A src
   git commit -m "Move model classes"
   git push
   ```

   Use `git add -A src` so git also records the files you moved **away**.

4. On GitHub, open the **Actions** tab to see the same checklist. The number in GitHub Classroom (for example `4/6`) is **how many tasks are DONE**, not a score.

**Do not edit `tests/`, `scripts/` or `.github/`.** Change code only in `src/`.

Do not use `private` on fields or methods (that is Lesson 5). Do **not** make fields `public` either. The only `private` in this lab is the constructor of `PriceUtil`. Do not use `extends`, `interface`, `abstract`, `protected`, `ArrayList` or `Scanner`.

### Before you start: the program already runs

```bash
javac -d out src/*.java
java -cp out Main
```

It prints the 8 lines of Task 6. Your goal: the **same output** from

```bash
javac -d out out src/com/campus/shop/model/Shop.java src/com/campus/shop/model/Product.java src/com/campus/shop/model/Date.java src/com/campus/shop/app/Main.java src/com/campus/shop/util/PriceUtil.java
java -cp out com.campus.shop.app.Main
```

`out/` and `.class` files are in `.gitignore`. Do not commit them.

> While you move the files, the whole program may not compile for a while. That is normal. The checklist compiles only the files each task needs, so a task that is done stays `DONE`.

### How to move a file safely

**Way 1 — IDE (recommended).** In VS Code, open the **Java Projects** view, right-click the class → **Refactor → Move** (or right-click the file → **Move**), and choose the package. Create the package first if needed (**New → Package**, name `com.campus.shop.model`). The IDE moves the file into the right folder and updates the `package` line and the imports.

**Way 2 — by hand.** Create the folders, move with `git mv`, then **edit the `package` line yourself**:

```bash
mkdir -p src/com/campus/shop/model src/com/campus/shop/util src/com/campus/shop/app
git mv src/Product.java src/com/campus/shop/model/Product.java
```

Then add `package com.campus.shop.model;` as the **first line** of the file.

> **Warning:** dragging a file in the file explorer only moves the file. It does **not** change the `package` line and does **not** add imports. The file is then in one folder but says it is in another package.

### The order inside a file

```java
package com.campus.shop.app;                 // 1. package (first line of code)

import com.campus.shop.model.Product;        // 2. imports
import static com.campus.shop.util.PriceUtil.toBaht;

public class Main {                          // 3. class
    ...
}
```

### Run one check

```bash
./scripts/run-test.sh ModelTest  src/com/campus/shop/model/Product.java     src/com/campus/shop/model
./scripts/run-test.sh PublicTest src/com/campus/shop/model/Product.java     src/com/campus/shop/model
./scripts/run-test.sh UtilTest   src/com/campus/shop/util/PriceUtil.java    src/com/campus/shop/model src/com/campus/shop/util
./scripts/run-test.sh AppTest    src/com/campus/shop/app/StoreReport.java   src/com/campus/shop/model src/com/campus/shop/app/StoreReport.java
./scripts/run-test.sh ImportTest src/com/campus/shop/app/Main.java          src/com
./scripts/check-run.sh
```

On Windows, use **Git Bash**. If you see `Permission denied`, put `bash` in front, for example `bash scripts/run-all.sh`.

### Read the result

Each check prints one line. `[x]` means it passes. `[ ]` means it fails, and the reason comes after it:

```
[x] each file starts with package com.campus.shop.model;
[ ] Shop.addProduct(Product) is public - it has no access keyword
```

The last line is the task status:

| Status | Meaning |
| --- | --- |
| `DONE` | All checks pass. |
| `INCOMPLETE (3/5 checks)` | You started, but some checks fail, the code does not compile, or the file is in the wrong folder. Read the `[ ]` lines. |
| `NOT STARTED` | The file for this task is not at its new path yet. |

`run-all.sh` prints a checklist like this:

```
Lab 3 - Packages and import : task checklist
--------------------------------------------
Task 1  model package .. DONE
Task 2  public ......... INCOMPLETE (8/10 checks)
        [ ] Shop.addProduct(Product) is public - it has no access keyword
        [ ] fields that are not constants are not public - field Product.name is public - only static final constants may be public
Task 3  util package ... DONE
Task 4  StoreReport .... INCOMPLETE (does not compile)
        StoreReport.java:6: error: cannot find symbol  class Date
Task 5  Main imports ... NOT STARTED
Task 6  Run full name .. NOT STARTED
--------------------------------------------
Done 2 of 6 tasks
```

## Task list

Tick a box when the task is `DONE`.

- [ ] Task 1 — model package
- [ ] Task 2 — public across packages
- [ ] Task 3 — util package
- [ ] Task 4 — StoreReport and the two Dates
- [ ] Task 5 — imports and import static in Main
- [ ] Task 6 — Run with the full name

---

## Part A — Model and util

### Task 1 — The model package (`ModelTest`)

- Move `Product`, `Shop` and `Date` into `src/com/campus/shop/model/`.
- Give each file the first line `package com.campus.shop.model;`
- The old files `src/Product.java`, `src/Shop.java`, `src/Date.java` must be **gone** (move, do not copy).

`Product`, `Shop` and `Date` are in the same package, so they use each other with **no import**.

**DONE when** all 5 checks pass:

1. The 3 files are in `src/com/campus/shop/model/`
2. The first line of code in each file is `package com.campus.shop.model;`
3. The 3 old files are gone
4. The classes load by their full name, for example `com.campus.shop.model.Product`
5. After compiling, `out/com/campus/shop/model/Product.class` exists — `out/` has the same folders as `src/`

### Task 2 — `public` across packages (`PublicTest`)

Classes in `app` and `util` will use the model classes. A member with **no access keyword** can be used **only inside its own package**. So make **exactly the members that other packages use** `public`:

| Class | Must be public |
| --- | --- |
| `Product` | both constructors, `printInfo()`, `getTotalProducts()`, `cheaper(...)`, constant `VAT` |
| `Shop` | constructor, `addProduct(...)`, `printSummary()` |
| `Date` | constructor (`toString()` already is) |

- The 3 classes are already `public class`. Keep it.
- Fields that are **not** constants (`name`, `price`, `items`, `day`, …) must **not** become `public`. Protecting fields is Lesson 5.
- A constant (`static final`) may be `public`, like `VAT`.

**DONE when** all 10 checks pass: every member in the table is `public`, the 3 classes are `public`, and no field that is not a constant is `public`.

### Task 3 — The util package (`UtilTest`)

- Move `PriceUtil` to `src/com/campus/shop/util/PriceUtil.java` with `package com.campus.shop.util;`
- `PriceUtil` uses `Product.VAT`, and `Product` is now in another package. Add:

  ```java
  import com.campus.shop.model.Product;
  ```

- Make `withVat`, `applyDiscount` and `toBaht` `public` (they stay `static`).
- The constructor stays **`private`** — nobody should create a `PriceUtil` object.

**DONE when** all 5 checks pass:

1. Right path and `package` line
2. The old `src/PriceUtil.java` is gone
3. The file has `import com.campus.shop.model.Product;`
4. The 3 methods are `public static` and still give `16.05 THB` and `200.00 THB`
5. The constructor is still `private`

## Part B — The app package

### Task 4 — StoreReport and the two Dates (`AppTest`)

`StoreReport` uses **two different classes called `Date`**:

- `saleDay` is **our** Date → `com.campus.shop.model.Date`
- `printedAtMillis()` uses **Java's** Date → `java.util.Date`

You cannot import both with the same simple name. So **import one, and write the other one with its full name**.

- Move `StoreReport` to `src/com/campus/shop/app/StoreReport.java` with `package com.campus.shop.app;`
- Import our Date: `import com.campus.shop.model.Date;`
- Keep `new java.util.Date()` with the full name. Do **not** add `import java.util.Date;`
- `StoreReport` and `Main` will be in the **same package**, so the members of `StoreReport` do **not** need `public`.

**DONE when** all 5 checks pass:

1. Right path and `package` line
2. The old `src/StoreReport.java` is gone
3. Field `saleDay` has the type `com.campus.shop.model.Date`
4. `printHeader()` prints `=== Campus Store (7/12/2026) ===`
5. `printedAtMillis()` returns the time now (± 5 seconds), and the file has no `import java.util.Date;`

### Task 5 — imports and `import static` in Main (`ImportTest`)

- Move `Main` to `src/com/campus/shop/app/Main.java` with `package com.campus.shop.app;`
- Import **each** model class it uses, **one class per line**:

  ```java
  import com.campus.shop.model.Product;
  import com.campus.shop.model.Shop;
  import com.campus.shop.model.Date;
  import com.campus.shop.util.PriceUtil;
  ```

  `import com.campus.shop.*;` does **not** work: `*` does not include sub-packages.

- Use `import static` for the two PriceUtil methods, then call them **without** the class name:

  ```java
  import static com.campus.shop.util.PriceUtil.toBaht;
  import static com.campus.shop.util.PriceUtil.withVat;
  ...
  System.out.println("Pen with VAT: " + toBaht(withVat(15.0)));
  ```

- **No** import for `StoreReport` (same package) and **none** for `String` or `System` (they are in `java.lang`).

**DONE when** all 5 checks pass:

1. Right path and `package` line
2. The old `src/Main.java` is gone
3. The whole project compiles
4. The file has the 2 `import static` lines, and no `PriceUtil.toBaht(` or `PriceUtil.withVat(`
5. No import of `StoreReport`, `java.lang` or `com.campus.shop.*`

### Task 6 — Run with the full name (`check-run.sh`)

Compile everything into `out/`, then run the class by its **full name**:

```bash
javac -d out src/com/campus/shop/model/Shop.java src/com/campus/shop/model/Product.java src/com/campus/shop/model/Date.java src/com/campus/shop/app/Main.java src/com/campus/shop/util/PriceUtil.java
java -cp out com.campus.shop.app.Main
```

`src/*.java` does **not** work any more: there are no `.java` files directly in `src/`. `src/com/campus/shop/*/*.java` means "every `.java` file in every folder under `com/campus/shop/`" (`model`, `util` and `app`).

`java -cp out Main` does **not** work any more. The class is now called `com.campus.shop.app.Main`, and the JVM needs the full name. It finds the file at `out/com/campus/shop/app/Main.class`.

**DONE when** `out/com/campus/shop/app/Main.class` exists and the output is exactly:

```
Products created: 3
Pen with VAT: 16.05 THB
Bag 20% off: 200.00 THB
Cheaper: P002 Pen - 15.0 THB (stock: 0)
Shop: Campus Store (3 products)
Total stock value: 1940.0 THB
=== Campus Store (7/12/2026) ===
Reports printed: 1
```

---

## Common mistakes

- **Dragging the file** in the file explorer: the file moves, but the `package` line stays wrong. The checklist says `file in the wrong folder` or `expected package ...`.
- **Copying instead of moving**: the old file in `src/` is still there. Delete it (or use `git mv`).
- `package` is **not** the first line of code: it must come before every `import` and the class.
- `import com.campus.shop.*;` to get the model classes: `*` does not include sub-packages.
- Making **fields** `public` to fix "cannot be accessed from outside package": make the **constructor or method** public, not the field.
- Adding `import java.util.Date;` next to our Date: two imports with the same simple name do not compile. Use the full name `java.util.Date` for Java's one.
- `java -cp out Main` after the move: use the full name `com.campus.shop.app.Main`.
