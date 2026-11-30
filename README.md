# Overview

As a software engineer, I wanted to learn Kotlin by building something small that I would actually use. I was most interested in how Kotlin handles null values, since bad input is one of the easiest ways to crash a program.

**kotlin-study-planner** is a study planner that runs in the terminal. You can add assignments with a due date, log study hours, mark work as done, remove an assignment and see what is due next. The app gives each assignment a code, so after typing a title once you only need the code to work with it. Everything is saved to a text file, so your assignments are still there when you open the app again.

## How to run it

You need a JDK and the Kotlin compiler. The scripts expect Kotlin to be installed with snap on Linux (`sudo snap install kotlin --classic`).

```
./run.sh     # builds and starts the app
./test.sh    # builds and runs the automated tests
```

You can also open the folder in IntelliJ IDEA and run `main` in `src/Main.kt`.

## Purpose

I tend to pile up school work until it becomes too much to handle, so I wanted a tool that shows me what is due and how much time I have spent on it. Writing it let me practise variables, expressions, conditionals, loops, functions and classes in Kotlin, as well as collections, data classes and the `when` keyword.

[Software Demo Video](http://youtube.link.goes.here)

# Development Environment

* IntelliJ IDEA and a Linux terminal (Ubuntu on WSL2)
* OpenJDK 21 and the Kotlin 2.4 compiler
* Git and GitHub for version control
* JUnit 5 with `kotlin.test` for the automated tests

The app is written in **Kotlin**. It uses only the Kotlin standard library and the Java standard library: `java.time` for dates, and `java.io` and `java.nio.file` for saving to a file.

# Useful Websites

* [Kotlin Tour](https://kotlinlang.org/docs/kotlin-tour-welcome.html)
* [Kotlin Docs](https://kotlinlang.org/docs/home.html)

# Future Work

* Let the user edit a title or due date
* Group assignments by course
* Show study hours for each day or week
* Add a graphical interface
