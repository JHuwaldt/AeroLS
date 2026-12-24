/*
 *  sweepLEvfn_sweep4_AR_taper - Method for calculating LE sweep of a vertical tail
 *              as a function of sweep4, AR and taper.
 *
 *   Copyright (C) 2001-2015 by Joseph A. Huwaldt
 *   All rights reserved.
 *   
 *   This library is free software; you can redistribute it and/or
 *   modify it under the terms of the GNU Lesser General Public
 *   License as published by the Free Software Foundation; either
 *   version 3 of the License, or (at your option) any later version.
 *   
 *   This library is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *   Lesser General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public License
 *  along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package jahuwaldt.js.pmethods.winggeom;

import jahuwaldt.js.ParamTools.AbstractParamMethod;
import jahuwaldt.js.param.Parameter;
import javax.measure.quantity.Dimensionless;
import javax.measure.quantity.Angle;
import javax.measure.unit.SI;

/**
 * Calculates leading edge vertical tail sweep angle based on the vertical
 * quarter chord sweep angle, vertical aspect ratio, and vertical taper ratio.
 *
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt Date: October 21, 2001
 * @version June 19, 2015
 */
public class sweepLEvfn_sweep4_AR_taper extends AbstractParamMethod<Angle> {

    /**
     * Constructor for this method.
     *
     * @param sweep4 Label for the "sweep at the 1/4 chord" parameter.
     * @param AR Label for the "aspect ratio" parameter.
     * @param taper Label for the "taper ratio" parameter.
     */
    public sweepLEvfn_sweep4_AR_taper(String sweep4, String AR, String taper) {
        _inputLabels = new String[3];
        _inputLabels[0] = sweep4;
        _inputLabels[1] = AR;
        _inputLabels[2] = taper;
    }

    /**
     * Calculates leading edge vertical tail sweep angle based on the vertical
     * quarter chord sweep angle, vertical aspect ratio, and vertical taper
     * ratio. Method:
     *      sweepLEv = atan( tan(sweep4) - 4/ARv/2*(0-1/4)*(1 - taper)/(1 + taper) )
     *
     * @param inputs Array of input parameters. [0=vertical quarter chord sweep
     *      angle (sweep4), 1=vertical aspect ratio (AR), 2=vertical taper ratio (taper)].
     * @return Vertical tail sweep angle at the leading edge in angular units.
     */
    @Override
    public Parameter<Angle> calc(Parameter[] inputs) {
        double sweep4 = inputs[0].doubleValue(SI.RADIAN);
        double AR = inputs[1].doubleValue(Dimensionless.UNIT);
        double taper = inputs[2].doubleValue(Dimensionless.UNIT);
        double sweepLE = Math.atan(Math.tan(sweep4) + (1 - taper) / (1 + taper) / AR / 2);
        return Parameter.valueOf(sweepLE, SI.RADIAN).to(inputs[0].getUnit());
    }

}
