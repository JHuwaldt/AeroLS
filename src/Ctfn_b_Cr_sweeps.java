/*
 *  Ctfn_b_Cr_sweeps - Method for calculating tip chord as a function of span, root chord
 *                     & two sweep angles.
 *
 *  Copyright (C) 2026 by Joseph A. Huwaldt 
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
 * Calculates the tip chord of a wing segment from its span, root chord and the sweep angles
 * of two chord fraction lines: <code>Ct = Cr + b*(tan(aft) - tan(forward))/df</code>, where
 * df is the chord fraction between the two lines.
 */
public class Ctfn_b_Cr_sweeps extends AbstractParamMethod<Length> {

    private final double _chordFraction;

    /**
     * @param b             The span of the segment.
     * @param cr            The root chord.
     * @param forward       The sweep angle of the forward line.
     * @param aft           The sweep angle of the aft line.
     * @param chordFraction The distance between the lines as a fraction of the chord: 0.25
     *                      (LE to 1/4 chord), 0.75 (1/4 chord to TE) or 1 (LE to TE).
     */
    public Ctfn_b_Cr_sweeps(String b, String cr, String forward, String aft,
            double chordFraction) {
        _inputLabels = new String[4];
        _inputLabels[0] = b;
        _inputLabels[1] = cr;
        _inputLabels[2] = forward;
        _inputLabels[3] = aft;
        _chordFraction = chordFraction;
    }

    @Override
    public Parameter<Length> calc(Parameter[] inputs) {
        double b = inputs[0].doubleValue(SI.METER);
        double cr = inputs[1].doubleValue(SI.METER);
        double tanFwd = Math.tan(inputs[2].doubleValue(SI.RADIAN));
        double tanAft = Math.tan(inputs[3].doubleValue(SI.RADIAN));
        double ct = cr + b * (tanAft - tanFwd) / _chordFraction;
        //  A pointed tip can round to a hair below zero. Anything more negative means
        //  that the lines cross before reaching the tip.
        if (ct < 0)
            ct = ct > -1e-9 * cr ? 0 : Double.NaN;
        return Parameter.valueOf(ct, SI.METER).to(inputs[1].getUnit());
    }
}
