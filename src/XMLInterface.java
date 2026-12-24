/*
 *  XMLInterface  -- A class that enables reading and writing XML data for AeroLS.
 *
 *  Copyright (C) 2002-2024, Joseph A. Huwaldt
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU General Public License
 *  as published by the Free Software Foundation; either version 2
 *  of the License, or (at your option) any later version.
 *  
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 *  Or visit:  http://www.gnu.org/licenses/gpl.html
 */

import jahuwaldt.aero.panelgeom.GeomComponent;
import jahuwaldt.aero.panelgeom.GeomNetwork;
import jahuwaldt.aero.panelgeom.GeomVehicle;
import jahuwaldt.js.ParamTools.AutoParam;
import jahuwaldt.js.ParamTools.Param;
import jahuwaldt.js.ParamTools.ParamDatabase;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;
import javax.measure.quantity.Dimensionless;
import javax.measure.unit.Unit;
import javolution.xml.stream.XMLInputFactory;
import javolution.xml.stream.XMLOutputFactory;
import javolution.xml.stream.XMLStreamConstants;
import javolution.xml.stream.XMLStreamException;
import javolution.xml.stream.XMLStreamReader;
import javolution.xml.stream.XMLStreamWriter;


/**
 * This class serves as an interface between the main AeroLS program and the
 * code for reading and writing data out to an XML file. This class uses the
 * Javolution XML streams that are part of JScience.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt,  Date: May 30, 2002
 * @version December 24, 2026
 */
public class XMLInterface {

    // Create a map of conversions from the old unit's package to the new one.
    private static final HashMap<String,String> UNIT_CONV = new HashMap();
    static {
        //  Define the unit conversions.
        UNIT_CONV.put("Feet", "ft");
        UNIT_CONV.put("Inches", "in");
        UNIT_CONV.put("Meters", "m");
        UNIT_CONV.put("Centimeters", "cm");
        
        UNIT_CONV.put("SqFeet", "ft^2");
        UNIT_CONV.put("SqInches", "in^2");
        UNIT_CONV.put("SqMeters", "m^2");
        UNIT_CONV.put("SqCentimeters", "cm^2");
        
        UNIT_CONV.put("Degrees", "deg");
        UNIT_CONV.put("Radians", "rad");
    }
    
	/**
	*  Method that converts this project's data to XML and writes
	*  that data out to the specified output stream (probably to a file).
	*/
	public static void outputToXML(OutputStream outStream, ProjectData data) throws IOException {

		//	Create XML root document element.
		Element root = new Element("document");

		//	Add the name of the project to the XML document.
		root.add("modelName").text(data.modelName);

		//	Add all the values and units of each parameter in the database to the XML document.
		addParamDatabase(root.add("parameters"), data.pdb);

		//  Add all the geometry to the XML document.
		GeomVehicle geometry = data.geometry;
		if (!geometry.isEmpty()) {
		    Element vehElement = root.add("geometry").add("vehicle");
		    vehElement.attribute("name", geometry.getName());
		    addComponents(vehElement, geometry);
		}

		//  Add the test conditions to the XML document.
		if (!data.testConditions.isEmpty())
		    addTestConditions(root.add("testConditions"), data.testConditions, data.beta);

		//	Write out the XML document.
		try {
		    XMLOutputFactory factory = XMLOutputFactory.newInstance();
		    factory.setProperty(XMLOutputFactory.INDENTATION, "  ");
		    XMLStreamWriter writer = factory.createXMLStreamWriter(outStream, "UTF-8");
		    writer.writeStartDocument("UTF-8", "1.0");
		    root.write(writer);
		    writer.writeEndDocument();
		    writer.close();

		} catch (XMLStreamException e) {
		    throw new IOException(e.getMessage(), e);
		}

	}
	
	/**
	*  Method that parses this project's data from the specified XML input stream.
	*  If a parameter object is encountered in the input file that doesn't exist
	*  in the supplied parameter database, it is simply skipped over.
	*
	*  @param  inStream  The input stream to an XML file that we are reading from.
	*  @param  pdb       The parameter database containing the parameters for this
	*                    program.
	*  @return A new ProjectData object with the new data from the file filled in.
	*  @throws IOException if the file can't be read or isn't an AeroLS file.
	*/
	public static ProjectData read(InputStream inStream, ParamDatabase pdb) throws IOException, Exception  {

		//	Read in the whole document before changing anything.
		Element root = parse(inStream);

	    //  Create a new project data container.
	    ProjectData data = new ProjectData(pdb);

	    try {
    		//	Extract the model name.
    		Element projNameElement = root.child("modelName");
    		if (projNameElement != null)
    			data.modelName = projNameElement.text.toString();

            //  Read in parameter database.
    	    inputParameters(root, data.pdb);

    	    //  Read in the geometry.
    	    inputGeometry(root, data.geometry);

    	    //  Read in the test conditions.
    	    inputTestConditions(root, data);

	    } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
	        //  Includes numbers and units that can't be parsed.
	        throw new IOException("The file has invalid data: " + e.getMessage(), e);
	    }

		return data;
	}

	/**
	*  Read an XML document into a tree of elements.
	*/
	private static Element parse(InputStream inStream) throws IOException {
	    Element root = null;
	    Deque<Element> open = new ArrayDeque<>();
	    try {
	        XMLStreamReader reader = XMLInputFactory.newInstance().createXMLStreamReader(inStream, "UTF-8");
	        while (reader.hasNext()) {
	            int event = reader.next();
	            if (event == XMLStreamConstants.START_ELEMENT) {
	                Element element = new Element(reader.getLocalName().toString());
	                for (int i = 0; i < reader.getAttributeCount(); ++i)
	                    element.attribute(reader.getAttributeLocalName(i).toString(),
	                            reader.getAttributeValue(i).toString());
	                if (open.isEmpty())
	                    root = element;
	                else
	                    open.peek().children.add(element);
	                open.push(element);

	            } else if (event == XMLStreamConstants.END_ELEMENT) {
	                open.pop();

	            } else if ((event == XMLStreamConstants.CHARACTERS || event == XMLStreamConstants.CDATA
	                    || event == XMLStreamConstants.SPACE || event == XMLStreamConstants.ENTITY_REFERENCE)
	                    && !open.isEmpty()) {
	                open.peek().text.append(reader.getText());
	            }
	        }
	        reader.close();

	    } catch (XMLStreamException | RuntimeException e) {
	        throw new IOException("The file is not a valid XML file: " + e.getMessage(), e);
	    }

	    if (root == null || !open.isEmpty() || !root.name.equals("document"))
	        throw new IOException("The file is not a complete AeroLS file.");
	    return root;
	}

	
	/**
	*  Method that loops through all the parameters in the parameter database and adds the 
	*  required data to the specified XML element.
	*/
	private static void addParamDatabase(Element parameters, ParamDatabase pdb) {
	
		for (Param param : pdb) {
            if (param == null) continue;
            
			//	Only save off parameters that have been manually input.
			boolean isManual = true;
			if (param instanceof AutoParam)
				isManual = ((AutoParam)param).isManuallyInput();
				
			if (isManual) {
			
				//	Get the value of this parameter in reference units.
				double value = param.getValue();
				
				//	Only output the value if it is an actual number.
				if (!Double.isNaN(value)) {
				
					//	Get the current units used by this parameter.
					Unit unit = param.getUnit();
			
					//	Get the name of the unit.
					String unitName = unit.toString();
			
					//	Create an XML element for this parameter.
					Element paramElement = parameters.add("param");
					paramElement.attribute("name", param.getLabel());
			
					//	Add the parameter value information.
					paramElement.add("value").text(Double.toString(value));
			
					//	Add the unit information.
					if (unitName != null && !unit.equals(Dimensionless.UNIT))
						paramElement.add("unit").text(unitName);
				}
			}
		}
		
	}
	
	
	/**
	*  Method that loops through all the components in the specified vehicle and adds that
	*  data to the specified XML element.
	*/
	private static void addComponents(Element parent, GeomVehicle vehicle) {
	
		for (Iterator i = vehicle.components(); i.hasNext();) {
		
			//	Extract component from vehicle.
			GeomComponent comp = (GeomComponent)i.next();
			
			//	Create an XML element for this component.
			Element element = parent.add("component");
			element.attribute("name", comp.getName());

			//  Add any networks contained in this component.
			addNetworks(element, comp);
		}
		
	}
	
	
	/**
	*  Method that loops through all the networks in the specified component and adds that
	*  data to the specified XML element.
	*/
	private static void addNetworks(Element parent, GeomComponent component) {
	
		for (Iterator i = component.networks(); i.hasNext();) {
		
			//	Extract network from component.
			GeomNetwork net = (GeomNetwork)i.next();
			
			//	Create an XML element for this component.
			Element element = parent.add("network");
			element.attribute("name", net.getName());
			element.attribute("strings", Integer.toString(net.getNumStrings()));
			element.attribute("points", Integer.toString(net.getNumPointsPerString()));

			//  Add arrays of data.
			addArray(element, net.getAllX(), "X");
			addArray(element, net.getAllY(), "Y");
			addArray(element, net.getAllZ(), "Z");
		}
		
	}

	
	/**
	*  Method that adds the specified 2D array to the specified XML element.
	*/
	private static void addArray(Element parent, double[][] array, String name) {

        if (array != null) {
		    //	Create an XML element for this component.
		    Element element = parent.add("array");
		    element.attribute("name", name);

		    for (double[] column : array) {
		        for (double value : column)
		            element.text.append(value).append(',');
		    }
        }
        
	}


	/**
	*  Method that outputs test condition breakpoints to the specified XML data element.
	*/
	private static void addTestConditions(Element parent, Hashtable<String,double[]> tc, double beta) {

        for (Map.Entry<String,double[]> entry : tc.entrySet()) {
            Element element = parent.add("table");
            element.attribute("name", entry.getKey());
            element.attribute("length", String.valueOf(entry.getValue().length));
            for (double value : entry.getValue())
                element.text.append(value).append(',');
        }
		
		//	Add sideslip parameter.
		Element element = parent.add("table");
		element.attribute("name", "Beta");
		element.attribute("length", "1");
		element.text(String.valueOf(beta));
        
	}

	
	/**
	*  Method that parses out parameter objects from the specified XML data element.
	*/
	private static void inputParameters(Element root, ParamDatabase pdb) throws Exception {

		//	Extract the list of parameters.
	    Element parameters = root.child("parameters");
		if (parameters == null)
		    return;
		
		//	Loop over all the parameters parsing each in turn.
		for (Element pElement : parameters.children("param")) {
			
			//	Extract a parameter with this name from the parameter database.
			Param param = pdb.get(pElement.require("name"));

			//  If the parameter doesn't exist in the database, just skip it.
			if (param != null) {
			
				//	Extract the new value for this parameter.
				double value = Double.NaN;
				Element element = pElement.child("value");
				if (element != null)
					value = Double.parseDouble(element.text.toString().trim());
				
				//	Extract the new units for this parameter.
				Unit unit = Dimensionless.UNIT;
				element = pElement.child("unit");
				if (element != null) {
					String unitName = element.text.toString().trim();
                    
                    //  Convert from the old unit package to the new one if necessary.
                    if (UNIT_CONV.containsKey(unitName))
                        unitName = UNIT_CONV.get(unitName);
                    
					unit = Unit.valueOf(unitName);
				}
			
				//	Finally, change this parameter's value and unit to match those read in
				//	from the XML file.
				if (param instanceof AutoParam)
				    ((AutoParam)param).makeManuallyInput();
				param.setUnit(unit);
				param.setValue(value);
				if (param instanceof AutoParam)
				    ((AutoParam)param).updateChildren();
			}
		}

	}


	/**
	*  Method that parses out geometry from the specified XML data element.
	*/
	private static void inputGeometry(Element root, GeomVehicle vehicle) throws IOException {

		Element element = root.child("geometry");
	    if (element != null)
	        element = element.child("vehicle");
	    if (element == null)
	        return;
	    vehicle.setName(element.require("name"));
	    
		//	Loop over all the components parsing each in turn.
		for (Element compElement : element.children("component")) {
		    GeomComponent comp = new GeomComponent(compElement.require("name"));

		    //  Read in all the networks that are a part of this component.
		    for (Element netElement : compElement.children("network")) {
		        int numStrings = Integer.parseInt(netElement.require("strings"));
		        int pntsPerString = Integer.parseInt(netElement.require("points"));

                double[][] xArray = inputArray(netElement, "X", numStrings, pntsPerString);
                double[][] yArray = inputArray(netElement, "Y", numStrings, pntsPerString);
                double[][] zArray = inputArray(netElement, "Z", numStrings, pntsPerString);
                if (xArray != null && yArray != null && zArray != null)
			        comp.add(new GeomNetwork(xArray, yArray, zArray, netElement.require("name")));
		    }

            //  Finally, add this component to the vehicle geometry list.
		    vehicle.add(comp);
		}

	}
	
	
	/**
	*  Return the named array of a network as [strings][points], or null if it has none.
	*/
	private static double[][] inputArray(Element network, String id, int cols, int rows) throws IOException {

	    for (Element element : network.children("array")) {
	        if (element.require("name").equals(id)) {
	            double[] data = parseNumbers(element.text, cols*rows);
	            double[][] array = new double[cols][];
	            for (int i=0; i < cols; ++i)
	                array[i] = Arrays.copyOfRange(data, i*rows, (i + 1)*rows);
	            return array;
	        }
	    }
		return null;
	}


	/**
	*  Method that parses out the given number of numbers separated by commas. The
	*  decimal separator is always ".".
	*/
	private static double[] parseNumbers(CharSequence data, int length) throws IOException {
	    String[] values = data.toString().trim().split(",");
	    if (values.length < length)
	        throw new IOException("The file is damaged: expected " + length
	                + " numbers but found " + values.length + ".");
	    double[] result = new double[length];
	    for (int i=0; i < length; ++i)
	        result[i] = Double.parseDouble(values[i].trim());
	    return result;
	}
	
	/**
	*  Method that parses out test conditions from the specified XML data element.
	*/
	private static void inputTestConditions(Element root, ProjectData projData) throws IOException {

		//	Extract the list of test condition objects.
	    Element element = root.child("testConditions");
	    if (element == null)
	        return;

	    for (Element table : element.children("table")) {
	        String key = table.require("name");
	        double[] bp = parseNumbers(table.text, Integer.parseInt(table.require("length")));

			if (key.equals("Beta"))
				projData.beta = bp[0];
			else
				//  Add this table of breakpoints to the test conditions table.
				projData.testConditions.put(key, bp);
        }
	    
	}

	/**
	*  An XML element with its attributes, text and child elements.
	*/
	private static final class Element {
	    final String name;
	    final Map<String,String> attributes = new LinkedHashMap<>();
	    final StringBuilder text = new StringBuilder();
	    final List<Element> children = new ArrayList<>();

	    Element(String name) {
	        this.name = name;
	    }

	    /** Add and return a new child element. */
	    Element add(String childName) {
	        Element child = new Element(childName);
	        children.add(child);
	        return child;
	    }

	    void attribute(String key, String value) {
	        attributes.put(key, value);
	    }

	    void text(String value) {
	        text.append(value);
	    }

	    /** Return the value of an attribute that must be present. */
	    String require(String key) throws IOException {
	        String value = attributes.get(key);
	        if (value == null)
	            throw new IOException("The <" + name + "> element has no \"" + key + "\" attribute.");
	        return value;
	    }

	    /** Return the first child with the given name, or null. */
	    Element child(String childName) {
	        for (Element child : children) {
	            if (child.name.equals(childName))
	                return child;
	        }
	        return null;
	    }

	    List<Element> children(String childName) {
	        List<Element> result = new ArrayList<>();
	        for (Element child : children) {
	            if (child.name.equals(childName))
	                result.add(child);
	        }
	        return result;
	    }

	    /** Write this element and its children. */
	    void write(XMLStreamWriter writer) throws XMLStreamException {
	        writer.writeStartElement(name);
	        for (Map.Entry<String,String> attribute : attributes.entrySet())
	            writer.writeAttribute(attribute.getKey(), attribute.getValue());
	        if (children.isEmpty()) {
	            writer.writeCharacters(text);
	        } else {
	            for (Element child : children)
	                child.write(writer);
	        }
	        writer.writeEndElement();
	    }
	}

}
