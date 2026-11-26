# Programming in Java (351 CS 2204) - Assignment 1 & 2

**Name:** HAJJ SULAIMAN
**Registration number:** 25311351025
**Programme:** BSc | **Lecturer submission deadline:** Friday, 27 November 2026

## Project layout
```
question1-bank/
  src/      InsufficientFundsException, BankAccount, Depositor, Withdrawer, BankApp
  applet/   BankApplet.java, bankapplet.html
question2-students/
  src/      Student, StudentRecordsManager
```

## How to run
```bash
# Question 1 (JDK 8+)
javac -d out1 question1-bank/src/*.java
java -cp out1 BankApp

# Question 1 applet (JDK 8 only)
cd question1-bank/applet
javac BankApplet.java
appletviewer bankapplet.html

# Question 2
javac -d out2 question2-students/src/*.java
java -cp out2 StudentRecordsManager
```

---

# Question 1: Exception Handling, Multithreading and Applets

## Introduction
A real bank account is touched by several actors at the same time, so a program that models one must be safe under concurrency and must handle errors without crashing. This essay explains how Program 1 uses exception handling, multithreading, inter-thread communication and an applet to build a multithreaded bank account system.

## Exception handling
Java handles runtime problems with `try`, `catch`, `finally`, `throw` and `throws`. In `BankApp`, the opening balance is read with `Scanner.nextDouble()`. Typing text such as `abc` raises `InputMismatchException`, which is caught so the program prints a message, discards the bad token and asks again instead of terminating. The `finally` block always runs, so the closing message "Input stage finished" is displayed whether input succeeded or failed.

```java
try {
    opening = in.nextDouble();
} catch (InputMismatchException e) {
    System.out.println("Invalid input: please type a number");
    in.next();
} finally {
    System.out.println("--- Input stage finished ---");
}
```

The program also defines a **user-defined checked exception**, `InsufficientFundsException`, by extending `Exception`. Because it is checked, the compiler forces callers to deal with it. `withdraw()` declares it with `throws` and raises it with `throw` when the amount is above the bank's limit of MWK 500,000:

```java
public synchronized void withdraw(double amount)
        throws InsufficientFundsException, InterruptedException {
    if (amount > WITHDRAWAL_LIMIT)
        throw new InsufficientFundsException("Exceeds limit", amount);
    ...
}
```
`throw` creates and raises one exception object; `throws` is part of the method signature and warns callers what may be raised.

## Multithreading
A thread is an independent path of execution. Java offers two ways to create one, and the program uses both:

| Approach | Class in program | Notes |
|---|---|---|
| Extend `Thread` | `Depositor` | Override `run()`; simple but uses up the single inheritance slot |
| Implement `Runnable` | `Withdrawer` | Pass to `new Thread(runnable)`; more flexible, preferred in practice |

Each thread performs five transactions and calls `Thread.sleep()` between them to simulate real-world delay. The threads are given different priorities with `setPriority()`: the depositor gets `MAX_PRIORITY` and the withdrawer `NORM_PRIORITY`. Priorities are only a hint to the scheduler, so output order is not guaranteed.

## Synchronization and inter-thread communication
If two threads change `balance` at once, updates can be lost (a race condition). Marking `deposit()` and `withdraw()` as `synchronized` makes each thread take the object's lock, so only one runs at a time.

Sometimes a thread must wait for a condition. When the balance is too low, the withdrawer calls `wait()`, which releases the lock and pauses the thread. When the depositor adds money it calls `notifyAll()`, waking the withdrawer to re-check. The check is placed in a `while` loop, not an `if`, to guard against spurious wake-ups. These three methods must be called inside synchronized code.

```java
while (balance < amount) { wait(); }   // in withdraw()
balance += amount; notifyAll();        // in deposit()
```

## Joining and the final balance
`main` starts both threads, then calls `depositor.join()` and `withdrawer.join()`. `join()` blocks the calling thread until the target thread finishes, so the final balance is printed only after all transactions are complete. Every transaction is printed as it happens.

## Applets
An applet is a Java program embedded in a web page. `BankApplet` extends `java.applet.Applet` and receives the account holder's name and bank name through `<param>` tags in the HTML `<applet>` tag, reading them with `getParameter()` in `init()` and drawing them in `paint(Graphics g)`. The lifecycle methods are:

| Method | When it is called |
|---|---|
| `init()` | Once, when the applet is first loaded |
| `start()` | After init, and each time the page becomes visible again |
| `paint()` | Whenever the display needs drawing |
| `stop()` | When the page is hidden or left |
| `destroy()` | Once, when the applet is unloaded |

Applets were removed from modern browsers and are deprecated in current Java, so this part is run with JDK 8 and `appletviewer`.

## Conclusion
Program 1 shows how `synchronized`, `wait()`/`notifyAll()` and `join()` keep shared data consistent across threads, how a custom checked exception enforces business rules, and how `try/catch/finally` makes input handling robust. The applet shows how parameters pass from HTML into Java. Together these cover the safe design of concurrent programs.

---

# Question 2: I/O Streams, Utility Classes and Event Handling

## Introduction
Programs become useful when they take input from users and keep data after they close. Program 2, a Student Records Manager, combines a graphical interface and event handling with Java's utility collections and file I/O.

## Event handling
Java uses the delegation event model: a *source* component (a button) generates an *event* object, and a registered *listener* handles it. Each button (Add, Save, Load, Display, Undo) has an `ActionListener` registered with `addActionListener()`, and its `actionPerformed()` method runs when it is clicked. The window uses a `WindowAdapter`, which lets the program override only `windowClosing()` instead of all seven `WindowListener` methods, so the window closes properly.

```java
addWindowListener(new WindowAdapter() {
    @Override public void windowClosing(WindowEvent e) { dispose(); System.exit(0); }
});
```

## Utility classes
- **Random** generates a student ID between 1000 and 9999. A loop repeats until the number is not already used, which makes IDs unique.
- **Date and GregorianCalendar** stamp each record with the date and time it was added: `new GregorianCalendar().getTime()`. A `SimpleDateFormat` converts it to text for saving and back when loading.
- **Vector** is a growable, synchronized list that stores the records in memory.
- **Enumeration** is the legacy iterator of Vector. `Display` calls `records.elements()` and loops with `hasMoreElements()` and `nextElement()`.
- **Stack** is a last-in, first-out collection. Each added record is pushed with `push()`; `Undo` checks `empty()`, looks at the top with `peek()` and removes it with `pop()`, then deletes that record from the Vector.
- **StringTokenizer** splits a saved line at commas when loading.
- **Scanner** reads console input for the search option.

## File I/O
Java has two families of streams. *Character streams* (`Reader`/`Writer`) handle text and apply character encoding; *byte streams* (`InputStream`/`OutputStream`) handle raw bytes. The program uses both:

| Task | Stream type | Class |
|---|---|---|
| Save to `students.txt` | Character | `BufferedWriter` wrapping `FileWriter` |
| Backup to `students.bak` | Byte | `FileOutputStream` |
| Load from `students.txt` | Character | `BufferedReader` wrapping `FileReader` |

Each record is written as one comma-separated line: `id,name,course,mark,timestamp`. Loading reads a line with `readLine()`, splits it with `StringTokenizer`, converts the fields and rebuilds the Vector. Commas typed into a field are replaced with spaces on entry so they cannot break the format. All streams are opened with try-with-resources so they are closed automatically.

## Error handling
`IOException` (including `FileNotFoundException`) is caught on both save and load and a clear message is shown. A non-numeric mark causes `NumberFormatException`, which is caught and reported without crashing; marks outside 0-100 are also rejected. Malformed lines in a file are counted and skipped.

## Console search
A "Search (Console)" button runs, on a separate thread so the window stays responsive, a `Scanner` prompt in the console that asks for a name and prints each matching record.

## Conclusion
Program 2 shows how the event model connects user actions to code, how the legacy collections (`Vector`, `Enumeration`, `Stack`) store and traverse data, and how character and byte streams persist it. Careful validation and exception handling make the program robust against bad input and file problems.
