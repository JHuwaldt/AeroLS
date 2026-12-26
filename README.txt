README for:  AeroLS Lifting Surface Aerodynamics Analysis
Written by:  Joseph A. Huwaldt <jhuwaldt@mac.com>
Version:  1.3.0
Date:  December 24, 2026
Platforms:  MacOS, Windows, UNIX
Web site:  https://github.com/JHuwaldt/AeroLS


AeroLS is an aerodynamic lifting surface analysis program. This means that it computes the effects of air flowing around thin (planform and camber only, no thickness) wings which are operating at a small angle of attack and sideslip in flow that is subsonic, steady, inviscid, and irrotational. AeroLS can be used to analyze any number of different lifting surfaces at a time, but cannot analyze the effects of bodies such as fuselages in combination with wings.

A user's guide explaining how to use the program and theory manual explaining how it works in some detail are provided with the software.

Installation Instructions:

MacOS:
You should have received this application as a compressed disk image file (AeroLS_#.#.#_MacOS.dmg). This disk image file, when mounted (by double-clicking on it), should contain the application icon (AeroLS), this readme file (README.txt), and some license related legalese.

To install this program, simply drag the AeroLS icon to a convenient location on your hard drive. In MacOS this is usually the "Applications" directory, but you are free to put it anywhere you want.

The application file should work properly on MacOS 14.5 and later right out of the box. No additional software required (you do not need to have Java installed).

On MacOS the security settings will prevent you from being able to run this program since it was downloaded from the internet and is does not have an Apple Developer ID signature (I am not an "identified developer").  After trying to run it the first time and dismissing the warnings, you will need to do the following:

1) Open System Preferences
2) Open Security & Privacy
3) Scroll down to "Security"
4) Find a message saying that AeroLS was prevented from running because it is from an unknown developer and click the "Run Anyway" button.

You should be able to run AeroLS from then on.


Windows:
You will first have to make sure that you have a Java 11 JRE or later installed on your computer.  If you do not, you can get it from:  https://www.java.com

You should have received this application as a ZIP archive file (AeroLS_#.#.#_Windows.zip). Uncompress this archive.  It contains an double-clickable JAR file named "AeroLS.jar", this readme file and some license information.

To install this program, simply drag the AeroLS.jar file to a convenient location on your hard drive.  It should work from anywhere.  Just double-click on this JAR file to run the program.


Linux (and many flavors of UNIX):
You will first have to make sure that you have a Java 11 JRE or later installed on your computer and on your search path.  If you do not, you can get it from:  http://java.com

You should have received this application as a compressed archive file (AeroLS_#.#.#_Linux_and_Others.tgz). After decompressing this file using "tar -xvzf AeroLS_#.#.#_Linux_and_Others.tgz", you will get a file named AeroLS.jar, this readme file and some license information.  This is a "double-clickable" jar file, or you can run it from the command line using:

java -jar AeroLS.jar

You may want to create a shell script to do this for you.

Revision History:
Unreleased
Results differ from those of version 1.3.0:
* Each control point is at the spanwise centroid of its panel's area instead of at mid-span. This only matters for tapered panels, and most for coarsely paneled pointed tips.
* The flow due to pitch, roll and yaw rates is evaluated at the quarter chord of each panel instead of at its control point.
* A bound vortex is now ignored only for points within 1/1,000,000 of the reference chord of its extension, instead of 1/20, which caused small jumps in the results.

Version: 1.3.0 24-DEC-2026
Results differ from those of earlier versions because errors in the solution were corrected:
* The panel span is applied after the equations are solved (wrong loads when spans were unequal).
* The sign of the sidewash due to yaw rate (yaw damping of a fin was positive).
* Rate derivatives are evaluated at the control point, and missing moment arm terms were added.
* Sideslip is now defined the same way everywhere.
* The control point (C.P.) setting is used, and a moment reference off the plane of symmetry is honored.
* The wake length no longer depends only on the largest Y coordinate, and singular equations are reported.
Other changes:
* Saving after opening a VL0 or GGP file no longer overwrites it, and other file and dialog errors were fixed.
* AeroLS asks to save unsaved changes before closing, quitting or opening another file.
* The references dialog has a Cancel button, and table views no longer show small values as zero.
* The New Wing Segment dialog calculates parameters again, and the span it calculates includes dihedral.
* Plots now use JFreeChart, with zoom, printing, copy, and PNG and SVG export.
* XML files are read and written with JScience. The file format is unchanged.
* Updated theory manual and user's guide sources.
* The license is now GPL version 3 or later.

Version: 1.2.2c 26-NOV-2026
* Fixed an issue with running on MacOS 27.2. Other OS versions are unchanged. 

Version: 1.2.2b 05-FEB-2025
* Fixed an issue with running on MacOS 15.1. Other OS versions are unchanged. 

Version: 1.2.2 21-JAN-2024
* Modified to remove the seriously out of date MRJAdapter and Bare Bones Browser Launcher libraries and replaced them 
with the now standard java.awt.Desktop class.
* Modified MacOS application bundle to work better on modern versions of MacOS.
* The MacOS version has a Java 11 compatible JRE bundled with the application (you do not need to have Java installed to run this version).
* Fixed some user interface bugs.

Version: 1.2.1 10-OCT-2020
Fixed a bug with an underlying library (MRJAdapter) that wasn't compatible with recent versions of Java (Java 15 in particular).

Version 1.2.0     27-JUN-2015
This update resuscitates this venerable program and modernizes much of the code base just enough that it can run on modern operating systems.  This update changes the package used for units, and fixes a number of user interface bugs.  This is also the first release that does not require an installer on Windows and Linux/UNIX.  However, the core code is unchanged and there are no new features.

Version 1.1.0     27-MAY-2004
* Started using a new library that improves MacOS X integration.  As a side-effect, the application on any platform can now have multiple main application windows open at a time and there is a "Windows" menu that can be used to navigate between all open windows.
* Switched to a new installer that works with Windows XP.

Version 1.0.0     21-DEC-2002
First public release of the AeroLS program.


Legal notice:
AeroLS is a lifting surface aerodynamic analysis program.
Copyright (C) 2002-2026  Joseph A. Huwaldt

This program is free software; you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation; either version 3 of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.

You should have received a copy of the GNU General Public License along with this program.  If not, see:
    https://www.gnu.org/licenses/

The source code for this program is available for download here:
https://github.com/JHuwaldt/AeroLS

Feel free to contact me if you have any problems or questions about this program.

Ad astra,

Joseph A. Huwaldt
jhuwaldt@mac.com
