/*
 *  TableWindow  -- A window that lists out tables output from AeroLS.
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

import jahuwaldt.io.ExtFilenameFilter;
import jahuwaldt.js.tables.CSVReader;
import jahuwaldt.js.tables.FDAReader;
import jahuwaldt.js.tables.FTableList;
import jahuwaldt.js.tables.FTableReader;
import jahuwaldt.js.tables.Float64Table;
import jahuwaldt.swing.AppUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FileDialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import javax.swing.Box;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import net.roydesign.app.AboutJMenuItem;
import net.roydesign.app.QuitJMenuItem;

/**
 * A Window for listing out a set of tables and allowing the user to interact
 * with them.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt, Date: June 27, 2002
 * @version June 25, 2015
 */
public class TableWindow extends JFrame {

    // Definition of this window's menus.
    private static final String[][] FILEM_STRINGS = {{"New", null, null},
    {"Open...", null, null},
    {null, null, null},
    {"Close", "W", "handleClose"},
    {"Save", null, null},
    {"Save To CSV...", null, "handleSaveToCSV"},
    {"Save To FDA...", null, "handleSaveToFDA"}};

    private static final String[][] EDITM_STRINGS = {{"Undo", "Z", null},
    {null, null, null},
    {"Cut", "X", null},
    {"Copy", "C", null},
    {"Paste", "V", null}};

    // The buttons used by this application.
    private final JButton removeButton = new JButton("Remove");
    private final JButton viewButton = new JButton("View");
    private final JButton lookupButton = new JButton("Lookup");
    private final JButton plotButton = new JButton("Plot");

    private static final FTableReader CSV_READER = new CSVReader();
    private static final FTableReader FDA_READER = new FDAReader();

    //  A file filter that recognizes MacOS file types.
    private final ExtFilenameFilter fnFilter = new ExtFilenameFilter();

    // The list of tables shown in the GUI.
    private JList tableList = null;

    // The data model for the tableList.
    private final DefaultListModel listModel;

    //  Database of all the tables that have been supplied to this window.
    private FTableList allTables = null;

    //  Reference to the last file that we referenced.
    private File lastFile;

    //  Reference to the application this window belongs to.
    private final AeroLS app;

    /**
     * Construct a new table window with the given name and database of tables.
     */
    public TableWindow(AeroLS app, String name, FTableList tdb) throws NoSuchMethodException {
        super(name);

        this.allTables = tdb;

        // Set up the file name filter.
        fnFilter.addExtension("fda");
        fnFilter.addExtension("csv");

        //  Have the window dispose of itself when it closes.
        this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        this.setResizable(true);
        this.app = app;

        // Set up buttons.
        ButtonL theBL = new ButtonL();
        removeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        removeButton.addActionListener(theBL);
        removeButton.setActionCommand("Remove");
        removeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        removeButton.setToolTipText("Removes the selected tables");
        plotButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        plotButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        plotButton.setToolTipText("Creates plots of the selected tables");
        plotButton.addActionListener(theBL);
        plotButton.setActionCommand("Plot");
        lookupButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        lookupButton.addActionListener(theBL);
        lookupButton.setActionCommand("Lookup");
        lookupButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lookupButton.setToolTipText("Lookup values in the selected tables");
        viewButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        viewButton.addActionListener(theBL);
        viewButton.setActionCommand("View");
        viewButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewButton.setToolTipText("View the data in tabular form");

        Box buttonBox = Box.createVerticalBox();
        buttonBox.add(Box.createVerticalStrut(6));
        buttonBox.add(viewButton);
        buttonBox.add(Box.createVerticalStrut(6));
        buttonBox.add(lookupButton);
        buttonBox.add(Box.createVerticalStrut(6));
        buttonBox.add(plotButton);
        buttonBox.add(Box.createGlue());
        buttonBox.add(removeButton);
        buttonBox.add(Box.createVerticalStrut(20));

        // Set up the table list.
        listModel = new DefaultListModel();

        tableList = new JList(listModel);
        tableList.setPrototypeCellValue("A Table Entry Size");
        tableList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane listScrollPane = new JScrollPane(tableList);
        listScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        // Add the input tables to the list model.
        for (Float64Table newTable : tdb) {
            listModel.addElement(newTable.getName());
        }

        //  Lay out the window.
        JPanel contentPanel = new JPanel(new BorderLayout());
        getContentPane().add(contentPanel);

        JLabel label = new JLabel("Select a table from the list:");
        JPanel panel = new JPanel();
        panel.add(label);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPanel.add(panel, BorderLayout.NORTH);
        contentPanel.add(listScrollPane, BorderLayout.CENTER);
        contentPanel.add(buttonBox, BorderLayout.EAST);

        //  Create a menu bar for this window.
        JMenuBar menuBar = createMenuBar();
        this.setJMenuBar(menuBar);
    }

    /**
     * Initializes the menus associated with this window.
     */
    private JMenuBar createMenuBar() throws NoSuchMethodException {

        JMenuBar menuBar = new JMenuBar();

        // Set up the file menu.
        JMenu menu = AppUtilities.buildMenu(this, "File", FILEM_STRINGS);
        menuBar.add(menu);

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
        menu = AppUtilities.buildMenu(this, "Edit", EDITM_STRINGS);
        menuBar.add(menu);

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
     * Handle the user choosing "Save To CSV" from the File menu. Saves the
     * selected tables to a CSV formatted file.
     */
    public void handleSaveToCSV(ActionEvent event) {

        if (allTables == null)
            return;

        // Get a list of the items the user has selected.
        List<String> selection = tableList.getSelectedValuesList();
        if (selection.isEmpty())
            return;

        // Bring up a file chooser.
        FileDialog fd = new FileDialog(this, "Save data file as: ", FileDialog.SAVE);
        if (lastFile != null) {
            if (!AppUtilities.isMacOS())
                fd.setFile(lastFile.getPath());
        } else
            fd.setFile("Untitled.csv");
        fd.setFilenameFilter(fnFilter);
        fd.setVisible(true);

        // Get user input from the file dialog.
        String fileName = fd.getFile();
        if (fileName != null) {

            // The user has supplied a file name/path, make sure it has an extension.
            if (!fileName.toLowerCase().endsWith(".csv"))
                fileName += ".csv";

            File theFile = new File(fd.getDirectory(), fileName);

            // Export the tables to the selected file.
            exportFile(theFile, selection, CSV_READER);

            lastFile = theFile;
        }

    }

    /**
     * Handle the user choosing "Save To FDA" from the File menu. Saves the
     * selected tables to a FDA formatted file.
     */
    public void handleSaveToFDA(ActionEvent event) {

        if (allTables == null)
            return;

        // Get a list of the items the user has selected.
        List selection = tableList.getSelectedValuesList();
        if (selection.isEmpty())
            return;

        // Bring up a file chooser.
        FileDialog fd = new FileDialog(this, "Save data file as: ", FileDialog.SAVE);
        if (lastFile != null) {
            if (!AppUtilities.isMacOS())
                fd.setFile(lastFile.getPath());
        } else
            fd.setFile("Untitled.fda");
        fd.setFilenameFilter(fnFilter);
        fd.setVisible(true);

        // Get user input from the file dialog.
        String fileName = fd.getFile();
        if (fileName != null) {

            // The user has supplied a file name/path, make sure it has an extension.
            if (!fileName.toLowerCase().endsWith(".fda"))
                fileName += ".fda";

            File theFile = new File(fd.getDirectory(), fileName);

            // Export the tables to the selected file.
            exportFile(theFile, selection, FDA_READER);

            lastFile = theFile;
        }

    }

    /**
     * Method that actually exports the selected tables to a disk file.
     */
    private void exportFile(File theFile, List<String> selection, FTableReader treader) {

        // Create a new table database containing only the selected tables.
        FTableList theTables = FTableList.newInstance();
        int length = selection.size();
        for (int i = 0; i < length; ++i)
            theTables.add(allTables.get(selection.get(i)));

        // Copy over the notes.
        theTables.addAllNotes(allTables.getAllNotes());

        FileOutputStream os = null;
        try {
            // Write out the selected tables to formatted table file.
            os = new FileOutputStream(theFile);
            treader.write(os, theTables);
            os.close();

        } catch (IOException e) {
            if (os != null)
                try {
                    os.close();
                } catch (IOException ex) { }
            theFile.delete();
            JOptionPane.showMessageDialog(this, e.getMessage(), "I/O Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Handle the user clicking on the "Remove" button. Removes the selected
     * tables from the list of currently open tables.
     */
    private void handleRemove() {

        if (!tableList.isSelectionEmpty()) {

            // Get a list of the items the user has selected.
            List<String> selection = tableList.getSelectedValuesList();
            int length = selection.size();
            StringBuilder buffer = new StringBuilder("Are you sure you want to remove these tables?\n    ");
            for (int i = 0; i < length; ++i) {
                buffer.append(selection.get(i));
                if (i < length - 1)
                    buffer.append(", ");
            }

            // Ask the user for confirmation.
            int result = JOptionPane.showConfirmDialog(this, buffer.toString(), "Warning",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (result == JOptionPane.YES_OPTION) {

                // The user has confirmed, so remove the selected tables from database and list.
                for (int i = 0; i < length; ++i) {
                    String table = selection.get(i);
                    allTables.remove(table);
                    listModel.removeElement(table);
                }

                if (allTables.size() == 0)
                    // No more tables, allow garbage collection on table database.
                    allTables = null;

                tableList.clearSelection();

                // Update the display.
                this.repaint();
            }
        }

    }

    /**
     * Handle the user clicking on the "View" button. Opens a window to allow
     * the user to view the contents of the table in a tabular fashion.
     */
    private void handleView() {
        if (!tableList.isSelectionEmpty()) {

            try {
                // Get a list of the items the user has selected.
                List<String> selection = tableList.getSelectedValuesList();
                int length = selection.size();

                for (int i = 0; i < length; ++i) {
                    // Create an instance of a view window for each selected table.
                    Float64Table theTable = allTables.get(selection.get(i));
                    TableViewWindow viewWindow = new TableViewWindow(app, theTable, lastFile);
                    viewWindow.pack();
                    AppUtilities.positionWindow(viewWindow, viewWindow.getWidth(), viewWindow.getHeight());
                    viewWindow.setVisible(true);
                    app.addWindow(viewWindow);
                }

            } catch (NoSuchMethodException e) {
                System.err.println("Menu action listener method not found!");
                e.printStackTrace();
            }
        }

    }

    /**
     * Handle the user clicking on the "Lookup" button. Opens a lookup window
     * and lets the user interactively lookup values in the table.
     */
    private void handleLookup() {
        if (!tableList.isSelectionEmpty()) {

            try {

                // Get a list of the items the user has selected.
                List<String> selection = tableList.getSelectedValuesList();
                int length = selection.size();

                for (int i = 0; i < length; ++i) {
                    // Create an instance of a lookup window for each selected table.
                    Float64Table theTable = allTables.get(selection.get(i));
                    LookupWindow lookup = new LookupWindow(app, theTable);
                    lookup.pack();
                    AppUtilities.positionWindow(lookup, lookup.getWidth(), lookup.getHeight());
                    lookup.setVisible(true);
                    app.addWindow(lookup);
                }

            } catch (NoSuchMethodException e) {
                System.err.println("Menu action listener method not found!");
                e.printStackTrace();
            }

        }

    }

    /**
     * Handle the user clicking on the "Plot" button. Opens a plot window and
     * displays the currently selected table's data.
     */
    private void handlePlot() {
        if (!tableList.isSelectionEmpty()) {

            try {

                // Get a list of the items the user has selected.
                List<String> selection = tableList.getSelectedValuesList();
                int length = selection.size();

                for (int i = 0; i < length; ++i) {
                    // Create an instance of a plot window for each selected table.
                    Float64Table theTable = allTables.get(selection.get(i));
                    TablePlotWindow plot = new TablePlotWindow(app, theTable);
                    AppUtilities.positionWindow(plot, plot.getWidth(), plot.getHeight());
                    plot.setVisible(true);
                    app.addWindow(plot);
                }

            } catch (NoSuchMethodException e) {
                System.err.println("Menu action listener method not found!");
                e.printStackTrace();
            }
        }

    }

    /**
     * Handle the user choosing "Close" from the File menu. This implementation
     * dispatches a "Window Closing" event to this window.
     */
    public void handleClose(ActionEvent event) {
        this.dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING));
    }

    /**
     * Defines a button listener for our buttons.
     */
    private class ButtonL implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent evt) {
            String cmd = evt.getActionCommand();
            
			if ( cmd.equals( "Remove" ) )
				handleRemove();
				
			else if ( cmd.equals( "Lookup" ) )
				handleLookup();
			
			else if ( cmd.equals( "View" ) )
				handleView();
			
			else if ( cmd.equals( "Plot" ) )
				handlePlot();
           
        }

    }

}
