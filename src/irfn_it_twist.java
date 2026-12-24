/*
 *  irfn_it_twist - Method for calculating root chord incidence as a function of it & twist.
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
 * Calculates root chord incidence as a function of the incidence angle of tip
 * chords and the twist angle.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt, Date: May 29, 2002
 * @version June 19, 2015
 */
public class irfn_it_twist extends AbstractParamMethod<Angle> {

    /**
     * Constructor for this method.
     *
     * @param it Label for the "incidence of the tip chord" parameter.
     * @param twist Label for the "root to tip twist angle" parameter.
     */
    public irfn_it_twist(String it, String twist) {
        _inputLabels = new String[2];
        _inputLabels[0] = it;
        _inputLabels[1] = twist;
    }

    /**
     * Calculates root chord incidence as a function of the incidence angle of
     * tip chords and the twist angle. Method: ir = it + twist
     *
     * @param inputs Array of input parameters. [0=incidence of tip chord (it),
     * 1=tip to root twist angle (twist)].
     * @return Root chord plane incidence angle.
     */
    @Override
    public Parameter<Angle> calc(Parameter[] inputs) {
        Parameter<Angle> it = inputs[0];
        Parameter<Angle> twist = inputs[1];
        Parameter<Angle> ir = it.plus(twist);
        return ir;
    }

}
