/*
 *  twistfn_ir_it - Method for calculating twist as a function of ir & it.
 *
 *   Copyright (C) 2002-2015 by Joseph A. Huwaldt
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

import jahuwaldt.js.ParamTools.AbstractParamMethod;
import jahuwaldt.js.param.Parameter;
import javax.measure.quantity.Angle;

/**
 * Calculates twist as a function of the incidence angles of the root and tip
 * chords.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt, Date: May 29, 2002
 * @version June 19, 2015
 */
public class twistfn_ir_it extends AbstractParamMethod<Angle> {

    /**
     * Constructor for this method.
     *
     * @param ir Label for the "incidence of the root chord" parameter.
     * @param it Label for the "incidence of the tip chord" parameter.
     */
    public twistfn_ir_it(String ir, String it) {
        _inputLabels = new String[2];
        _inputLabels[0] = ir;
        _inputLabels[1] = it;
    }

    /**
     * Calculates twist as a function of the incidence angles of the root and
     * tip chords. Method: twist = ir - it
     *
     * @param inputs Array of input parameters. [0=incidence of root chord (ir),
     * 1=incidence of tip chord (it)].
     * @return Twist angle.
     */
    @Override
    public Parameter<Angle> calc(Parameter[] inputs) {
        Parameter<Angle> ir = inputs[0];
        Parameter<Angle> it = inputs[1];
        Parameter<Angle> twist = ir.minus(it);
        return twist;
    }

}
