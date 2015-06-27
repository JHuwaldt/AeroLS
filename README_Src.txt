AeroLS Source Code README
June 27, 2015

Most of the source code for AeroLS is protected either by the General Public License (GPL) or by the Library General Public License (LGPL) or is public domain.  Copies of both licenses are provided along with the source code and the header of each source file indicates it's legal status (GPL, LGPL, public domain, or not written by me).

The AeroLS source code is 100% pure Java.  It uses a number of open source libraries all of which are included in the source distribution.

AeroLS is set up to use the Apache ant build system (http://ant.apache.org/).  To build AeroLS from the DOS or Unix command line, cd into the AeroLS project directory, edit the "build.xml" file for your platform's needs (possibly to remove the MacOS X specific builds if you are not interested in that), and execute the "ant" command.  This will compile the program, place a double-clickable JAR file in the "dist" directory, and create a MacOS X application bundle in the "dist" directory.

To execute the program, you would execute the following command under Windows (at the DOS prompt) or the Unix command line:

cd dist
java -jar AeroLS.jar

Or double-click on the JAR file found at that location.

On a Mac, you can just double-click on the application found under "dist".

That's all I can think of right now.  If you have any other problems with the source code, don't be afraid to contact me.

Ad astra,

Joseph A. Huwaldt
jhuwaldt@mac.com
