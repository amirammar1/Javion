<img src="resources/Pictures/EPFL.png" alt="EPFL logo" width="90" align="right">

# Javion CS108-2023, by Amir Ammar and Paul Tercier



## Description

<p align="center">
	<img src="resources/Pictures/javion.png" alt="Javion overview" width="360" />

</p>
Javion is the programming project for the second semester 2023 of the first-year Bachelor's degree in Computer Science 
at EPFL. The aim of this project is to improve our use of Java, in particular by using advanced concepts in Java.
This course is given by Mr. Schinz, you can find all the archives of our course and the project instructions on the site
dedicated to his course [CS-108](https://cs108.epfl.ch/
).

Javion uses the data received by the [AirSpy R2](https://airspy.com/airspy-r2/) to determine the position of each 
aircraft in range and displays this information on an interactive map. Users can view the location of each aircraft,
its altitude, speed, and other relevant information in real-time. The project also can use directly raw messages in a 
.bin file. With an ```<PATH>``` to a .bin file containing raw messages the main will read all the message and update 
the GUI with a time simulation based on the timestamp of the decoded messages.
```bash
java --enable-preview -cp out/production/javions_skeleton/ --module-path <JAVAFX_PATH> --add-modules javafx.controls ch.epfl.javions.gui.Main <FILE_PATH.bin>
```
If you have a radio do not put anything in args `<FILE_PATH.bin>`.


## Interface
The [main class](src/ch/epfl/javions/gui/Main.java) inside the gui
package is composed of two part the map were the aircraft are placed
and the table were we can see all the information that are parsed by the demodulator and the message samples reader.


## Installation
We use javaFx for the GUI. In case you get this Error: <font color="red">JavaFX runtime components are missing,
and are required to run this application</font>. You just have to add this line in the VM option 

 `--module-path $JFX_PATH$ --add-modules javafx.controls`

 On IntelliJ : Edit Configurations > Modify options > Add VM options > Insert the line in VM options

## Java version
For this project we used java 17.0.5. You can check your version with this command 
```java --version```. You should have something like this if you have the right version.
```bash
java 17.0.5 2022-10-18 LTS
Java(TM) SE Runtime Environment (build 17.0.5+9-LTS-191)
Java HotSpot(TM) 64-Bit Server VM (build 17.0.5+9-LTS-191, mixed mode, sharing)
```
If that is not the case you can download java with this 
[link](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html).



## Testing
During this project, we used the plugin [JUnit](https://junit.org/junit5/). More precisely you have to install the
"junit-jupiter-5.8.1.jar" this could be done with maven directly on IntelliJ (or on 
[Maven](https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-api/5.8.1/)). There is two types of tests : those 
([Path](test/ch/epfl/javions)) made by us and the tests given at the end of each step by the teacher. 


