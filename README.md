# CSCI 468 - Systems

This is the root folder for CSCI 468 - Compilers at Montana State University.

You can find the following content in it:

* `/capstone` - Instructions on how to create your capstone documentation
* `/meta` - Class syllabus, documentation & lectures
* `/src` - Code for the class
* `autograder.py` - The autograder script
* `pom.xml` - The Maven Project File

## Student Info

Please update [`/meta/student.json`](./meta/student.json) file to contain your information.

## Autograder

The [autograder](autograder.py) is run every time you push to Github.  Results can be found in
[releases](../../releases).

Each checkin will run all the tests and create a release with a timestamp associated with it.

To turn in an assignment you will submit the URL of one of these releases with the test results
as a URL in Canvas.