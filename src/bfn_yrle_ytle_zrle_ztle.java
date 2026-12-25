/*
 *  bfn_yrle_ytle_zrle_ztle - Method for calculating wing span as a function of yrle, ytle,
 *                            zrle & ztle.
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
 * Calculates the true span of a wing segment (along the panel, including dihedral) from
 * the Y and Z locations of the root and tip leading edges.
 */
public class bfn_yrle_ytle_zrle_ztle extends AbstractParamMethod<Length> {

    public bfn_yrle_ytle_zrle_ztle(String yrle, String ytle, String zrle, String ztle) {
        _inputLabels = new String[4];
        _inputLabels[0] = yrle;
        _inputLabels[1] = ytle;
        _inputLabels[2] = zrle;
        _inputLabels[3] = ztle;
    }

    @Override
    public Parameter<Length> calc(Parameter[] inputs) {
        double dy = inputs[1].doubleValue(SI.METER) - inputs[0].doubleValue(SI.METER);
        double dz = inputs[3].doubleValue(SI.METER) - inputs[2].doubleValue(SI.METER);
        double b = Math.hypot(dy, dz);
        //  A tip inboard of the root gives a negative span, which the verifier rejects.
        if (dy < 0)
            b = -b;
        return Parameter.valueOf(b, SI.METER).to(inputs[0].getUnit());
    }
}
