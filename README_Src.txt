AeroLS Source Code README
May 30, 2004

Most of the source code for AeroLS is protected either by the General Public License (GPL) or by the Library General Public License (LGPL).  Copies of both licenses are provided along with the source code and the header of each source file indicates it's legal status (GPL, LGPL, public domain, or not written by me).

AeroLS uses the JDOM Beta 8 package, with JAXP and Crimson for reading and writing XML files.  The binaries for JDOM Beta 8 (jdom.jar, jaxp.jar & crimson.jar) are provided for convenience along with this source archive in the JARs directory.  More information and the latest version of JDOM can be obtained here:
http://www.jdom.org

AeroLS uses my 2D Plotting package which is included in binary form in the JARs directory as Plot2D.jar.  This library is protected by the LGPL.  Source code and the latest version can be obtained from the following URL:
http://homepage.mac.com/jhuwaldt/java/Packages/Plot/PlotPackage.html

In order to compile the source code yourself, you will need to make sure that these JAR files are on your class path.

The AeroLS source code is 100% pure Java.  It uses the MRJ Adapter library (http://www.roydesign.net/mrjadapter/) to provide MacOS X specific behavior.  This library will do something appropriate on non-Mac platforms, but adds specific behavior that Mac users expect (Mac users are very particular you know).  I have included the 1.0.6 version of this library with this archive for your convenience.  When compiling, just make sure that MRJAdapter.jar is on your class path.

AeroLS uses Ostermiller's Browser Opener package to handle the user clicking on hyperlinks in the about box.  I have included the 1.03.00 version of the Ostermiller Utilities with this archive for your convenience.  When compiling, just make sure that ostermillerutils_1_03_00.jar is on your class path.

To compile AeroLS on a Windows platform (at the DOS prompt), you would execute the following command:

cd AeroLSSrc

javac -classpath JARs\MRJAdapter.jar;JARs\ostermillerutils_1_03_00.jar;JARs\crimson.jar;JARs\jaxp.jar;JARs\jdom.jar;JARs\Plot2D.jar;. *.java

Under UNIX (or MacOS X) you would use the following command:

javac -classpath JARs/MRJAdapter.jar:JARs/ostermillerutils_1_03_00.jar:JARs/crimson.jar:JARs/jaxp.jar:JARs/jdom.jar:JARs/Plot2D.jar:. *.java

The only difference is the path separation character.

To execute the program, you would execute the following command under Windows (at the DOS prompt):

java -cp JARs\MRJAdapter.jar;JARs\ostermillerutils_1_03_00.jar;JARs\crimson.jar;JARs\jaxp.jar;JARs\jdom.jar;JARs\Plot2D.jar;. AeroLS

If you use a development environment (IDE) such as Visual Age you will need to do whatever is appropriate in that IDE to add these JAR files to your classpath when compiling and running the program.

That's all I can think of right now.  If you have any other problems with the source code, don't be afraid to contact me.

Ad astra,

Joseph A. Huwaldt
jhuwaldt@mac.com
