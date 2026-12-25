/*
 *  bfn_yrle_ytle_dihed - Method for calculating wing span as a function of yrle, ytle
 *                        & dihedral.
 *
 *  Copyright (C) 1998 - 2026 by Joseph A. Huwaldt 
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
import javax.measure.quantity.Length;
import javax.measure.unit.SI;

/**
 * Calculates the true span of a wing segment (along the panel) from the Y locations of
 * the root and tip leading edges and the dihedral angle.
 */
public class bfn_yrle_ytle_dihed extends AbstractParamMethod<Length> {

    public bfn_yrle_ytle_dihed(String yrle, String ytle, String dihed) {
        _inputLabels = new String[3];
        _inputLabels[0] = yrle;
        _inputLabels[1] = ytle;
        _inputLabels[2] = dihed;
    }

    @Override
    public Parameter<Length> calc(Parameter[] inputs) {
        double dy = inputs[1].doubleValue(SI.METER) - inputs[0].doubleValue(SI.METER);
        double cos = Math.cos(inputs[2].doubleValue(SI.RADIAN));
        //  The Y locations of a vertical segment say nothing about its span.
        double b = Math.abs(cos) < 1e-9 ? Double.NaN : dy / cos;
        return Parameter.valueOf(b, SI.METER).to(inputs[0].getUnit());
    }
}
