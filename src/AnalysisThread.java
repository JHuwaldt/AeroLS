/*
 *  AnalysisThread  -- Thread that carries out the analysis done by the AeroLS program.
 *
 *   Copyright (C) 2002-2024 by Joseph A. Huwaldt
 *   All rights reserved.
 *   
 *   This library is free software; you can redistribute it and/or
 *   modify it under the terms of the GNU Lesser General Public
 *   License as published by the Free Software Foundation; either
 *   version 3 of the License, or (at your option) any later version.
 *
 *   This library is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU Lesser General Public License for more details.
 *
 *   You should have received a copy of the GNU Lesser General Public License
 *   along with this library.  If not, see <https://www.gnu.org/licenses/>.
 */

import jahuwaldt.aero.AeroReference;
import jahuwaldt.aero.panelgeom.GeomVehicle;
import jahuwaldt.js.ParamTools.Param;
import jahuwaldt.js.tables.FTableList;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.MDIApplication;
import jahuwaldt.swing.ProgressBarHandler;
import java.awt.Component;
import javax.measure.quantity.Area;
import javax.measure.quantity.Length;
import javax.measure.unit.SI;
import javax.measure.unit.Unit;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * A thread that analyzes the specified geometry at the specified test
 * conditions.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt, Date: June 13, 2002
 * @version December 26, 2026
 */
public class AnalysisThread extends Thread implements ParamNames {

    //  Debug flag.
    private static final boolean DEBUG = false;

    //  Reference to this project's data container.
    private final ProjectData pdata;

    //	The parent component of this layer array.
    private final Component parentComp;

    //  Run on the event thread when the analysis ends, however it ends.
    private final Runnable whenDone;

    /**
     * Construct this analysis thread.
     *
     * @param data A reference to the data structure for this model.
     * @param parent This is the parent component used for displaying error
     * dialogs.
     * @param whenDone Run on the event thread after the analysis has finished,
     * failed or been canceled.
     */
    public AnalysisThread(ProjectData data, Component parent, Runnable whenDone) {
        pdata = data;
        parentComp = parent;
        this.whenDone = whenDone;
    }

    /**
     * Method that actually does the analysis. This method is called
     * automatically when the user executes the Thread.start() method. Do not
     * call this method directly!
     */
    @Override
    public void run() {
        try {
            runAnalysis();
        } finally {
            SwingUtilities.invokeLater(whenDone);
        }
    }

    private void runAnalysis() {
        
        if (DEBUG)
            System.out.println("Starting analysis...");

        //  Check to make sure there is geometry to analyze.
        if (pdata.geometry.getNumberOfPanels() < 1) {
            showError(null, "There is no geometry to analyze.", "No Geometry");
            return;
        }

        //	Show a progress dialog.
        ProgressBarHandler progBar = new ProgressBarHandler("Analyzing \"" + pdata.modelName + "\"...", parentComp);
        
        try {

            FTableList tables = analyze(pdata, progBar);
            if (DEBUG)
                System.out.println("tables = " + tables);
            
            progBar.setProgress(1);

            //  Display the results. Swing components are only used on the event thread.
            SwingUtilities.invokeLater(() -> showResults(tables));
            
        } catch (InterruptedException e) {
			//	If the user cancels, just return.
            
        } catch (IllegalStateException e) {
            showError(parentComp, e.getMessage(), "Analysis Error");
            
        } catch (Throwable e) {
            System.err.println("Error:  " + e);
            e.printStackTrace();
            showError(parentComp, e.toString(), "Unknown Error");
        }
        
        progBar.setProgress(1);
        
        if (DEBUG)
            System.out.println("Analysis complete.");
    }

    private void showResults(FTableList tables) {
        try {
            TableWindow resultsWindow = new TableWindow(pdata.modelName + " Results", tables);
            resultsWindow.pack();

            //  Position the window so that each new window can be seen.
            AppUtilities.positionWindow(resultsWindow, resultsWindow.getWidth(), resultsWindow.getHeight());

            resultsWindow.setVisible(true);
            MDIApplication.addWindow(resultsWindow);

        } catch (NoSuchMethodException e) {
            e.printStackTrace();
            showError(parentComp, e.toString(), "Unknown Error");
        }
    }

    private static void showError(Component parent, String message, String title) {
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(parent, message, title,
                JOptionPane.ERROR_MESSAGE));
    }

    /**
     * Analyze the geometry in the supplied project at its test conditions.
     *
     * @param pdata A reference to the data structure for the model.
     * @param progBar Displays progress and allows the user to cancel. May be null.
     * @return The tables of results.
     * @throws InterruptedException if the user cancels the analysis.
     */
    static FTableList analyze(ProjectData pdata, ProgressBarHandler progBar) throws InterruptedException {

        //	Extract the reference geometry.
        Param param = pdata.pdb.get(SREF);
        double Sref = param.getValue();
        double SrefRU = param.get().doubleValue(Area.UNIT);
        Unit<Area> areaUnit = param.getUnit();
        param = pdata.pdb.get(CREF);
        double crefRU = param.get().doubleValue(Length.UNIT);
        Unit<Length> lengthUnit = param.getUnit();
        param = pdata.pdb.get(BREF);
        double brefRU = param.get().doubleValue(Length.UNIT);
        param = pdata.pdb.get(XMRC);
        double XmrcRU = param.get().doubleValue(Length.UNIT);
        param = pdata.pdb.get(YMRC);
        double YmrcRU = param.get().doubleValue(Length.UNIT);
        param = pdata.pdb.get(ZMRC);
        double ZmrcRU = param.get().doubleValue(Length.UNIT);
        AeroReference ref = new AeroReference(Sref, areaUnit, crefRU, brefRU,
                XmrcRU, YmrcRU, ZmrcRU, SI.METER);
        ref.changeLengthUnits(lengthUnit);
        if (!(SrefRU > 0 && crefRU > 0 && brefRU > 0))
            throw new IllegalStateException(
                    "The reference area, span and chord must be greater than zero.");
        if (DEBUG)
            System.out.println("Sref = " + SrefRU + ", cref = " + crefRU + ", bref = " + brefRU);

        //  Extract the Mach number breakpoints.
        double[] machBP = pdata.testConditions.get(pdata.indepNames[0]);

        //  Extract the angle of attack breakpoints.
        double[] alphaBP = pdata.testConditions.get(pdata.indepNames[1]);

        //  Extract the sideslip angle in degrees.
        double beta = pdata.beta;

        //	Generate the geometry related data that we need.
        double cp = pdata.pdb.get(CP).getValue();
        if (!(cp > 0.25 && cp <= 1))
            throw new IllegalStateException("The control point location (C.P.) must be "
                    + "behind the quarter chord and no farther than the trailing edge.");
        VLGeometry geom = new VLGeometry(pdata.geometry, cp, true);
        if (progBar != null)
            progBar.setProgress(0.01F);

        //  Inputs required to calculate the downwash matrix.
        double wakeTE = wakeEnd(pdata.geometry, crefRU);
        //  The tolerance only has to screen out round off: beyond the ends of a bound vortex
        //  the velocity near its line is small and well behaved.
        double tol = 1e-6 * crefRU;

        //  Create an analysis object.
        VLAnalysis analysis = new VLAnalysis(geom, ref, machBP, alphaBP, beta, tol, wakeTE);

        //  Run the analysis.
        return analysis.run(progBar, 0.99F);
    }

    /**
     * Return the X location where the trailing vortices end: far enough behind the model
     * that the truncation doesn't matter.
     */
    private static double wakeEnd(GeomVehicle geometry, double cref) {
        double halfSpan = Math.max(Math.abs(geometry.getMinY()), Math.abs(geometry.getMaxY()));
        double length = geometry.getMaxX() - geometry.getMinX();
        double height = geometry.getMaxZ() - geometry.getMinZ();
        double size = Math.max(Math.max(2 * halfSpan, length), Math.max(height, cref));
        return geometry.getMaxX() + 100 * size;
    }
    
}
