# Specs

## Schema

```text
customer(_name_: text, credit: integer)
account(_no_: text, balance: float)
depositor(_cname_: text, _ano_: text)
transfer(src: text, tgt: text, timestamp: date, amount: float)

src, tgt are FK to account
where _[name]_ indicates primary key.
```

The schema induces a relationship between customers, funds $(A, B)$, according to which customer $A$ funds the customer $B$ if and only if $A$ is the depositor of an account $acc_A$ and $B$ is the depositor of an account $acct_B$, so that there is a tuple in the `transfer` relation whose `src` attribute is $acc_A$ and whose `tgt` attribute is $acc_B$.

## Objective

You will compute the table

```text
influence(who: text, whom: text)
```

which records that customer whom can be reached from customer who in the graph along a path of one or more funds edges. In other wors, table influence is the transitive closure of relationship funds. `influence.who` and `influence.whom` are foreign keys referencing the `customer` table

## Requirements

- You will implement the computation of the transitive closure using semi-naive evaluation and logarithmic convergence.
- Your Java program must create and fill table `influence` using the information in table transfer.
- You may create any other auxiliary helper tables you might need. For example, as shown in class,
you will need a Delta table to detect termination of the computation and to use in the semi-naive
evaluation. Any extra tables must be created from your Java program. Please make sure to clean up
after your program, dropping at the end the Delta table as well as any other auxiliary tables you have
created.
- Make sure that your program can be run repeatedly without requiring manual dropping of tables. To this end, start the program with `DROP TABLE IF EXISTS` commands for the influence table, and end it by dropping all auxiliary tables you may have created. This will help you
in development and will allow us to re-run your program on different inputs. We cannot intervene manually in 200 submissions and you risk losing the points for the affected tests.
- You must avoid as much as possible transferring data between your Java program and the database server. Recall that in real deployment scenarios, the Java client resides on a different machine than the database server so communication is expensive. This means that data manipulation should be done exclusively using SQL commands executed on the server, rather than by transferring data to the client and processing there. In other words, the client side should be used for control only, not for computation. Leave the heavy lifting to the SQL server, this is what it was designed for. In particular, store the output of your SQL queries directly at the server, without first pulling their tuples to the Java client. The sole exception is the query checking the emptiness of the Delta table; this query is allowed to send back to the client a single tuple per iteration. The result of your computation will therefore not be printed from your Java program, but must be simply left in the influence table at the server. These constraints were also communicated in class, see the recording addressing JDBC and the connection to HW5.
- Please call the database `ftm.db`, as we will be testing your code with that name.
- You are **not** allowed to use recursive SQL queries. This exercise is meant to reinforce the use of JDBC, and the more efficient implementation of transitive closure.
- The order of tuples in the solution does not matter.
- You don’t need to output anything. We will be testing for the contents of the influence table.
- We are not testing for efficiency/speed of your program. But try to avoid making it unnecessarily complicated.

## Constraints

Produce a single self-contained Java source file that we can compile without needing any
other file from you, and that uses the JDBC driver. Assume that this driver is in the same directory as the source file.

1. The file should be named ’FTM.java’.
2. Don’t put your class into any java package.
3. The test will run on our database where the `customer`, `account`, `depositor` and `transfer` tables will have been created for you.
4. Before turning in, make sure your file compiles and runs properly on your machine using the following commands:
Test commands for Linux/Mac (In Windows, just change ‘:’ to ‘;’):

```bash
javac -cp ./postgres-42.7.11.jar:. FTM.java
java -cp ./postgres-42.7.11.jar:. FTM
```

5. To connect to the autograder database, please use the following line in your FTM.java:
`conn = DriverManager.getConnection(”jdbc:postgresql://localhost:5432/ftm”, ”autograder”, ””);`