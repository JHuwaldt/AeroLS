/*
 *  dihedfn_b_zrle_ztle - Method for calculating dihedral as a function of span, zrle, & ztle.
 *
 *  Copyright (C) 2002 - 2015 by Joseph A. Huwaldt
 *  All rights reserved.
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

import jahuwaldt.js.ParamTools.AbstractParamMethod;
import jahuwaldt.js.param.Parameter;
import javax.measure.quantity.Angle;
import javax.measure.unit.SI;

/**
 * Calculates dihedral as a function of wing span and the Z locations of the LE
 * of the root and tip chords.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt Date: May 23, 2002
 * @version June 19, 2015
 */
public class dihedfn_b_zrle_ztle extends AbstractParamMethod<Angle> {

    /**
     * Constructor for this method.
     *
     * @param b Label for the "wing span" parameter.
     * @param zrle Label for the "Z coord of root chord leading edge" parameter.
     * @param ztle Label for the "Z coord of tip chord leading edge" parameter.
     */
    public dihedfn_b_zrle_ztle(String b, String zrle, String ztle) {
        _inputLabels = new String[3];
        _inputLabels[0] = b;
        _inputLabels[1] = zrle;
        _inputLabels[2] = ztle;
    }

    /**
     * Calculates dihedral as a function of wing span and the Z locations of the
     * LE of the root and tip chords. Method:
     *      dihedral = asin( (ztle-zrle)/b )
     *
     * @param inputs Array of input parameters. [0=wing span (b), 1=Z location
     *  of root chord LE (zrle), 2=Z location of tip chord LE (ztle)].
     * @return Wing dihedral angle in angular units.
     */
    @Override
    public Parameter<Angle> calc(Parameter[] inputs) {
        double b = inputs[0].doubleValue(SI.METER);
        double zrle = inputs[1].doubleValue(SI.METER);
        double ztle = inputs[2].doubleValue(SI.METER);
        double sin = (ztle - zrle) / b;
        //  Unit conversions can leave a vertical segment a hair outside the domain of asin.
        if (Math.abs(sin) > 1 && Math.abs(sin) < 1 + 1e-9)
            sin = Math.signum(sin);
        double dihed = Math.asin(sin);
        return Parameter.valueOf(dihed, SI.RADIAN);
    }

}
