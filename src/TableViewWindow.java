/*
*  TableViewWindow  -- A window that displays the contents of an analysis table.
*
*   Copyright (C) 2002-2015 by Joseph A. Huwaldt
*   All rights reserved.
*   
*   This library is free software; you can redistribute it and/or
*   modify it under the terms of the GNU Lesser General Public
*   License as published by the Free Software Foundation; either
*   version 2.1 of the License, or (at your option) any later version.
*   
*   This library is distributed in the hope that it will be useful,
*   but WITHOUT ANY WARRANTY; without even the implied warranty of
*   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
*   Library General Public License for more details.
*
*  You should have received a copy of the GNU Lesser General Public License
*  along with this program; if not, write to the Free Software
*  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*  Or visit:  http://www.gnu.org/licenses/lgpl.html
*/

import jahuwaldt.js.tables.CSVReader;
import jahuwaldt.js.tables.FDAReader;
import jahuwaldt.js.tables.FTableList;
import jahuwaldt.js.tables.FTableReader;
import jahuwaldt.js.tables.Float64Table;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.DecimalField;
import jahuwaldt.swing.TableClipboardAdapter;
import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Date;
import javax.swing.DefaultCellEditor;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;
import net.roydesign.app.AboutJMenuItem;
import net.roydesign.app.QuitJMenuItem;


/**
*  A window for displaying and optionally saving an analysis table.
*  Derived from "TableWindow.java" in my Plot Digitizer program.
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author  Joseph A. Huwaldt,   Date:  June 27, 2002
*  @version June 23, 2015
*/
public class TableViewWindow extends JFrame {

	/**
	*  Definitions for our map window's menus.
	**/
	private static final 
		String[][] FILEM_STRINGS ={		{ "New", "N", null },
										{ "Open...", "O", null },
										{ null, null, null },
										{ "Close", "W", "handleClose" },
										{ "Save", "S", null },
										{ "Save To CSV...", null, "handleSaveAs" } };
	private static final int kNewItem = 0;
	private static final int kOpenItem = 1;
	private static final int kCloseItem = 3;
	private static final int kSaveItem = 4;
	private static final int kSaveAsItem = 5;
	private static final int kQuitItem = 7;
	

	private static final 
		String[][] EDITM_STRINGS = {		{ "Undo", "Z", null },
										{ null, null, null },
										{ "Cut", "X", null },
										{ "Copy", "C", "handleCopy" },
										{ "Paste", "V", "handlePaste" } };
	private static final int kUndoItem = 0;
	private static final int kCutItem = 2;
	private static final int kCopyItem = 3;
	private static final int kPasteItem = 4;

    private static final FTableReader CSV_READER = new CSVReader();

	//	The last file opened by the user.
	private File lastFile;

	//  An adapter that will place our table data on the clipboard in an
	//  Excel compatible format.
	TableClipboardAdapter clipboard;
	
	//	Number formats used to parse/format text strings.
	NumberFormat nfd = (DecimalFormat)NumberFormat.getInstance();
	NumberFormat nfi = (DecimalFormat)NumberFormat.getInstance();

	//	The table to be displayed in this window.
	Float64Table table;
	
	//	Names of the independent and dependent variables in the table.
	private String[] names;
	
	//	Array used to set position in a multi-dimensional table.
	private int[] pos;
	
	//  A reference to the main application class.
	private AeroLS app;
	

	/**
	*  Constructs a table view window.
	*/
	public TableViewWindow(AeroLS app, Float64Table tbl, File lastFile) throws NoSuchMethodException {
		super( tbl.toString() );
		
		this.app = app;
		this.lastFile = lastFile;
		this.setResizable( true );

        nfi.setMinimumFractionDigits(2);
		nfd.setMinimumFractionDigits(4);
        
		//	Save off the table.
		this.table = tbl;

		//  Allocate memory for some arrays.
		int numDims = tbl.getDimensions();
		names = new String[numDims+1];
		pos = new int[numDims];
		
		//	Create a column for each independent variable followed by the dependent.
		for (int i=0; i < numDims; ++i)
		    names[i] = tbl.getIndepName(i).toString();
		names[numDims] = tbl.getName().toString();
		
        // Create a table to show the data.
        final DecimalField decField = new DecimalField(8, nfd);
        DefaultCellEditor decEditor = new DefaultCellEditor(decField) {
            //Override DefaultCellEditor's getCellEditorValue method
            //to return an Float, not a String:
            @Override
            public Object getCellEditorValue() {
                return nfd.format(decField.getValue());
            }
        };
        TableModel dataModel = new ViewTableModel();
        JTable tableView = new JTable(dataModel);
        tableView.setDefaultEditor(String.class, decEditor);
        tableView.setCellSelectionEnabled(true);
        clipboard = new TableClipboardAdapter(tableView);
        JScrollPane scrollpane = new JScrollPane(tableView);
        scrollpane.setPreferredSize(new Dimension(250, 300));

		//	Layout the main window.
		Container cp = getContentPane();
		cp.add(scrollpane, BorderLayout.CENTER);
		
		//  Create a menu bar for this window.
		JMenuBar menuBar = createMenuBar();
		this.setJMenuBar(menuBar);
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
		QuitJMenuItem quit = app.getQuitJMenuItem();
		quit.addActionListener(new ActionListener() {
            @Override
			public void actionPerformed(ActionEvent e) {
				app.handleQuit(e);
			}
		});
		if (!QuitJMenuItem.isAutomaticallyPresent()) {
			menu.addSeparator();
			menu.add(quit);
		}

		// Set up the edit menu.
		menu = AppUtilities.buildMenu( this, "Edit", EDITM_STRINGS );
		menuBar.add( menu );

		//  Create a Window's menu.
		menu = app.newWindowsMenu("Windows");
		menuBar.add(menu);
		
		//	Create an about menu item.
		AboutJMenuItem about = app.createAboutMenuItem();
		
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


	/**
	*  Handles the user choosing "Copy" from the Edit menu.
	*/
	public void handleCopy( ActionEvent event ) {
	    clipboard.copy();
	}
	
	/**
	*  Handles the user choosing "Paste" from the Edit menu.
	*/
	public void handlePaste( ActionEvent event ) {
	    try {
	        clipboard.paste();
	    } catch (Exception e) {
	        //  Simply ignore any attempt to paste bad data.
	    }
	}
	
	/**
	*  Handles the user choosing "Save To CSV..." from the File menu.
	*  Allows the user to save the table to disk as a CSV file.
	*/
	public void handleSaveAs( ActionEvent event ) {
	
		// Bring up a file chooser.
		FileDialog fd = new FileDialog( this, "Save data table as: ", FileDialog.SAVE );
        if (lastFile != null) {
		    if (!AppUtilities.isMacOS())
			    fd.setFile(lastFile.getPath());
		} else
		    fd.setFile("Untitled.csv");
		fd.setVisible(true);
		String fileName = fd.getFile();

		if ( fileName != null ) {

			// The user has chosen a file, make sure it has a csv extension.
			if (!fileName.toUpperCase().endsWith(".CSV")) {
				fileName = fileName + ".csv";
			}
			File theFile = new File( fd.getDirectory(), fileName );
			
			//	Get a CSV file reader/writer to write out the file.
			FTableReader writer = CSV_READER;
			
			//	Create a table database to save.
			FTableList db = FTableList.newInstance();
            db.add(table);
						
			//	Add a comment to the table database saying how it was created.
			db.addNote(table.toString());
			StringBuilder buffer = new StringBuilder("Date: ");
			Date theDate = new Date();
			buffer.append(DateFormat.getDateInstance( DateFormat.SHORT ).format( theDate ));
			buffer.append(", ");
			buffer.append(DateFormat.getTimeInstance().format( theDate ));
			db.addNote(buffer.toString());
			
			//	Write out the file.
            FileOutputStream os = null;
			try {
                os = new FileOutputStream(theFile);
				writer.write(os, db );
                
			} catch (IOException e) {
				JOptionPane.showMessageDialog( this, e.toString(), "I/O Error",
						JOptionPane.ERROR_MESSAGE );
			} finally {
                if (os != null)
                    try {
                        os.close();
                } catch (IOException ex) { }
            }
		}
	}
	
	/**
	*  Handle the user choosing "Close" from the File menu.  This implementation
	*  dispatches a "Window Closing" event to this window.
	*/
	public void handleClose( ActionEvent event ) {
		this.dispatchEvent( new WindowEvent( this, WindowEvent.WINDOW_CLOSING ) );
	}


    /**
    *  A model for our table that figures out what value to put
    *  in what cell.
    */
	private class ViewTableModel extends AbstractTableModel {
	    
        // These methods always need to be implemented.
        @Override
        public int getColumnCount() { return names.length; }
        @Override
        public int getRowCount() { return table.size(); }
        
        @Override
        public Object getValueAt(int row, int col) {
        	String value;

        	int numDims = table.getDimensions();
        	if (col == numDims) {
                //  We are dealing with the dependent value.
        	    
        	    //  Determine position in the table.
        	    pos = tablePosition(row, numDims, pos);

        	    //  Get the value from the table.
        		value = nfd.format(table.get(pos));
        		
        	} else {
        	    //  We are dealing with one of the independents.

                //  Determine position in the table.
        	    int idx = indepPosition(row, col);

        	    //  Get the value from the table.
        		value = nfi.format(table.getBreakpoint(col, idx));
        	}

        	return value;
        }

        // The default implementations of these methods in
        // AbstractTableModel would work, but we can refine them.
        @Override
        public String getColumnName(int column) {return names[column];}
        @Override
        public Class getColumnClass(int col) {return getValueAt(0,col).getClass();}
        @Override
        public boolean isCellEditable(int row, int col) {
            boolean value = true;
            if (col < table.getDimensions())
                value = false;
            return value;
        }
        @Override
        public void setValueAt(Object aValue, int row, int col) {
        	try {
        		
            	int numDims = table.getDimensions();
            	if (col == numDims) {
                    //  We are dealing with the dependent value.
        	    
        		    float value = nfd.parse((String)aValue).floatValue();
        		    
            	    //  Determine position in the table.
            	    pos = tablePosition(row, numDims, pos);

                    //  Set the dependent value.
                    table.set(pos, value);

            	} else {
            	    //  We are dealing with one of the independents.

        		    float value = nfi.parse((String)aValue).floatValue();
        		    
                    //  Determine position in the table.
            	    int idx = indepPosition(row, col);

                    //  Set the independent value.
        			table.setBreakpoint(col, idx, value);
        		}
        		
        	} catch (ParseException e) {
        		JOptionPane.showMessageDialog( TableViewWindow.this, "Illegal input, please try again.",
							"Parsing Error", JOptionPane.ERROR_MESSAGE );
				TableViewWindow.this.repaint();
        	}
        	
        }


        private int[] tablePosition(int row, int numDims, int[] pos) {
            
            int numElements = table.size();
    	    for (int i=0; i < numDims; ++i) {
    		    numElements /= table.getNumBreakpoints(i);

    		    int idx = 0;
    		    if (numElements > 1) {
    	            int diff = row - numElements;
    	            while (diff >= 0) {
    	                diff -= numElements;
    	                ++idx;
    	            }

    	        } else
    	            idx = row;
    		    pos[i] = idx;
    		    row -= idx*numElements;
    	    }

    	    return pos;
        }

        private int indepPosition(int row, int dimension) {
            int numDim = table.getDimensions();
            int denom = 1;
            for (int i=dimension + 1; i < numDim; ++i)
                denom *= table.getNumBreakpoints(i);


            int offset = 0;
            for (int i=0; i < numDim; ++i) {
                if (i != dimension) {
                    int prod = 1;
                    for (int k=i+1; k < numDim; ++k)
                        prod *= table.getNumBreakpoints(k);

                    if (prod != 1)
                        offset += (int)(row/prod)*prod;
                }
            }

            int pos = (row - offset)/denom;                
            return pos;
        }
        
     }
     
}
