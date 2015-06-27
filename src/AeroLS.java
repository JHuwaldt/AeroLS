/*
*  AeroLS  -- An application that computes the aerodynamic characteristics of a thin lifting surface
*
*  Copyright (C) 2002-2015, Joseph A. Huwaldt
*
*  This program is free software; you can redistribute it and/or
*  modify it under the terms of the GNU General Public License
*  as published by the Free Software Foundation; either version 2
*  of the License, or (at your option) any later version.
*  
*  This program is distributed in the hope that it will be useful,
*  but WITHOUT ANY WARRANTY; without even the implied warranty of
*  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
*  GNU General Public License for more details.
*
*  You should have received a copy of the GNU General Public License
*  along with this program; if not, write to the Free Software
*  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*  Or visit:  http://www.gnu.org/licenses/gpl.html
*/

import com.centerkey.utils.BareBonesBrowserLaunch;
import jahuwaldt.io.ExtFilenameFilter;
import jahuwaldt.js.ParamTools.ParamException;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.MDIApplication;
import jahuwaldt.swing.SplashScreen;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FilenameFilter;
import java.net.URL;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;
import net.roydesign.app.AboutJMenuItem;
import net.roydesign.app.QuitJMenuItem;
import net.roydesign.ui.StandardMacAboutFrame;


/**
*  An application for analyzing the aerodynamic characteristics
*  of winged vehicles using a thin lifting surface method.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author    Joseph A. Huwaldt,    Date:  May 14, 2002
*  @version   June 26, 2015
*/
public class AeroLS extends MDIApplication {

	// Some strings of information about this program.
	private static final String aName = "AeroLS Lifting Surface Aero";	//	Application/Applet Title or Name.
	private static final String	aVersion = "1.1.0";						//	Version string.
	private static final String aAuthor = "Joseph A. Huwaldt";			//	Author string.
	private static final String aModDate = "June 26, 2015";				//	Modification date string.
	private static final String cwYear = "2002-2015";					//	Copywrite year.

	// Definition of this application's menus.
	private static final 
		String[][] FILEM_STRINGS = {		{ "New", "N", "handleNew" },
										{ "Open...", "O", "handleOpen" },
										{ null, null, null },
										{ "Close", "W", "handleClose" },
										{ "Save", "S", null },
										{ "Save As...", null, null } };

	private static final 
		String[][] EDITM_STRINGS = { 	{ "Undo", "Z", null },
										{ null, null, null },
										{ "Cut", "X", null },
										{ "Copy", "C", null },
										{ "Paste", "V", null } };


	//	The extension used for data files.
	private static final String EXTENSION = ".xml";

	/**
	*  A file filter that recognizes MacOS file types.
	*/
	private final ExtFilenameFilter fnFilter = new ExtFilenameFilter();
	
	
    //-----------------------------------------------------------------------------------
    /**
     * Entry point for this application. This is where it starts up from.
     */
    public static void main(String[] args) {

        // All code that creates or interacts with Swing components must run on the
        // event dispatch thread.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                //	Display splash screen at applications startup.
                URL resource = AeroLS.class.getResource("images/SplashScreen.jpg");
                new SplashScreen(resource, null, SplashScreen.ONE_SECOND*6);
            }
        });
        
        try {
            Thread.sleep(SplashScreen.ONE_SECOND*3);
        } catch (Exception e) { }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Set the system look and feel to hide that hideous Java LAF.
                    AppUtilities.setSystemLAF();

                    // MacOS X users like the menu bar to be at the top of the screen.
                    // This does nothing on non-MacOS platforms.
                    System.setProperty("apple.laf.useScreenMenuBar", "true");

                    // Create an instance of our application to get things rolling.
                    new AeroLS();

                } catch (NoSuchMethodException e) {
                    e.printStackTrace();
                    AppUtilities.showException(null, "No Such Method Error",
                            "Copy the following message and e-mail it to the author:", e);
                    System.exit(0);

                } catch (ParamException e) {
                    JOptionPane.showMessageDialog(null, e.getMessage(), "Parameter Error",
                            JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                    System.exit(0);

                } catch (Throwable e) {
                    e.printStackTrace();
                    AppUtilities.showException(null, "Unexpected Error",
                            "Copy the following message and e-mail it to the author:", e);
                    System.exit(0);
                }
            }
        });

    }


    /**
    *  Construct a new AeroLS application and open an empty window.
    */
    public AeroLS() throws ParamException, NoSuchMethodException, Exception {
        super(aName);

		// Set up the file name filter.
		fnFilter.addExtension( EXTENSION );
		fnFilter.addExtension( "VL0" );
		fnFilter.addExtension( "ggp" );
		
		//  Create the menu bar.
		JMenuBar menuBar = createMenuBar();
	    
		// Add the menu bar to this application.
		//  Cause the application to stay open when the last window is closed under MacOS.
		//  When the last window is closed, a menu bar will remain for the application with no
		//  window open.  This is standard MacOS behavior and will not happen on other platforms.
		setFramelessJMenuBar( menuBar );
		
		//  Create a main window frame for this application.
		AppWindow window = new AppWindow(this);
		this.addWindow(window);
		window.setVisible(true);
    }
    

	/**
	*  Method that returns a reference to the file name filter for this application.
	*/
	public FilenameFilter getFileNameFilter() {
		return fnFilter;
	}
	
	/**
	*  Create an about menu item for use in this application.
	*/
    @Override
	public AboutJMenuItem createAboutMenuItem() {
	
		AboutJMenuItem about = this.getAboutJMenuItem();
		about.addActionListener(new ActionListener() {
            @Override
			public void actionPerformed(ActionEvent e) {
				//  Load in the application's icon image.
				Icon appIcon = null;
				try {
					URL imgURL = ClassLoader.getSystemResource("images/Icon64x64.gif");
					appIcon = new ImageIcon(imgURL);
				} catch (Exception ex) {
                    ex.printStackTrace();
                }
				
                if (appIcon == null)
                    //  Use a generic icon since this app can't read it's custom icon.
                    appIcon = UIManager.getIcon("OptionPane.informationIcon");
                
				//  Create a standard looking dialog box that displays the credits.
				String credits = "<html><body><b>Author:</b><br>" + aAuthor + "<br>";
				credits += "<a href=\"mailto:jhuwaldt@mac.com\">jhuwaldt@mac.com</a><br>";
				credits += "<br><b>Special thanks to:</b>";
				credits += "<br><b>Bare Bones Browser Launch</b><br><a href=\"http://www.centerkey.com/java/browser/\">http://www.centerkey.com/java/browser/</a><br>";
				credits += "by Dem Pilafian: &nbsp;<a href=\"mailto:dem@pilafian.com\">dem@pilafian.com</a><br>";
				credits += "<br><b>JScience</b><br><a href=\"http://jscience.org/\">http://jscience.org/</a><br>";
				credits += "by Jean-Marie Dautelle: &nbsp;<a href=\"mailto:jean-marie@dautelle.com\">jean-marie@dautelle.com</a><br>";
				credits += "<br><b>MRJ Adapter</b><br><a href=\"http://mrjadapter.dev.java.net/\">http://mrjadapter.dev.java.net/</a><br>";
				credits += "by Steve Roy: &nbsp;<a href=\"mailto:steveroy@dev.java.net\">steveroy@dev.java.net</a><br>";
				credits += "<P ALIGN=CENTER><BR>" + aName + " comes with ABSOLUTELY NO WARRANTY;";
				credits += "<BR>This is free software, and you are welcome to redistribute ";
				credits += "it and it's source code under certain conditions.";
				credits += "<BR>Source code is available at:";
				credits += "<BR><a href=\"http://thehuwaldtfamily.org/java/Applications/AeroLS/AeroLS.html\">";
				credits += "http://thehuwaldtfamily.org/java/Applications/AeroLS/AeroLS.html</a></P>";
				credits += "</body></html>";
				StandardMacAboutFrame f = new StandardMacAboutFrame(aName, aVersion + " - " + aModDate);
				f.setApplicationIcon(appIcon);
				f.setCopyright("Copyright " + cwYear + ", " + aAuthor);
				f.setCredits(credits, "text/html");
                f.setHyperlinkListener(new HyperlinkListener() {
                    @Override
                    public void hyperlinkUpdate(HyperlinkEvent e) {
                        if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
                            //  Display the selected URL in the default browser for this platform.
                            BareBonesBrowserLaunch.openURL(e.getURL().toString());
                        }
                    }
                });
                f.setVisible(true);
			}
		});
		
		return about;
	}


	/**
	*  Handles the user choosing "Open" from the File menu.
	*  Allows the user to choose an file to open.
	*/
	public void handleOpen( ActionEvent event ) {
	
	}
	
	/**
	*  Handle the user requesting a new document window.
	*  Creates a new instance of this application's main document window.
	*
	*  @param  event  The event that caused this method to be called.  May be "null"
	*                 if this method is called by MDIApplication or one of it's subclasses.
	*  @return A reference to the window created or null if no window is created.
	*/
    @Override
	public Frame handleNew( ActionEvent event) {
		AppWindow window = null;
		
		try {
		
			window = new AppWindow(this);
			window.setVisible(true);
			this.addWindow(window);
			
        } catch (NoSuchMethodException e) {
			e.printStackTrace();
			AppUtilities.showException(null, "No Such Method Error",
						"Copy the following message and e-mail it to the author:", e);
		
		} catch (ParamException e) {
		    JOptionPane.showMessageDialog( null, e.getMessage(), "Parameter Error",
								    JOptionPane.ERROR_MESSAGE );
            e.printStackTrace();
            
		} catch (Throwable e) {
			e.printStackTrace();
			AppUtilities.showException(null, "Unexpected Error",
							"Copy the following message and e-mail it to the author:", e);
		}
		
		return window;
	}
	
	/**
	*  Initializes the menus associated with this window.
	*/
	private JMenuBar createMenuBar() throws NoSuchMethodException {

		JMenuBar menuBar = new JMenuBar();
		
		// Set up the file menu.
		JMenu menu = AppUtilities.buildMenu( this, "File", FILEM_STRINGS );
		menuBar.add( menu );

		//  Add a Quit menu item.
		QuitJMenuItem quit = this.getQuitJMenuItem();
		quit.addActionListener(new ActionListener() {
            @Override
			public void actionPerformed(ActionEvent e) {
				handleQuit(e);
			}
		});
		if (!QuitJMenuItem.isAutomaticallyPresent()) {
			menu.addSeparator();
			menu.add(quit);
		}

		// Set up the edit menu.
		menu = AppUtilities.buildMenu( this, "Edit", EDITM_STRINGS );
		menuBar.add( menu );

		//	Create an about menu item.
		AboutJMenuItem about = createAboutMenuItem();
		
		//	Create a "Help" menu for non-MacOS platforms.
		if (!AboutJMenuItem.isAutomaticallyPresent()) {
			//	Create Help menu.
			menu = new JMenu("Help");
			menuBar.add(menu);
			
			//	Add the "About" item to the Help menu.
			menu.add(about);
		}
		
		return menuBar;
	}

}

