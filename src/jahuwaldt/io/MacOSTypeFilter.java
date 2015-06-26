/**
*  Please feel free to use any fragment of the code in this file that you need
*  in your own work. As far as I am concerned, it's in the public domain. No
*  permission is necessary or required. Credit is always appreciated if you
*  use a large chunk or base a significant product on one of my examples,
*  but that's not required either.
*      --- Joseph A. Huwaldt
**/
package jahuwaldt.io;

import java.io.FilenameFilter;
import java.io.File;
import java.util.Vector;
import java.util.Enumeration;
import com.apple.mrj.MRJOSType;
import com.apple.mrj.MRJFileUtils;


/**
*  This class is a filename filter that optionally filters using
*  MacOS file and creator types or file suffixes or a combination.
*  If the program is running on a platform other than the MacOS,
*  then the MacOS file types and creators are ignored and filtering
*  is done by suffix alone.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author    Joseph A. Huwaldt    Date:  March 17, 2000
*  @version   November 18, 2007
**/
public class MacOSTypeFilter implements FilenameFilter {

	/**
	*  This string can be passed as a wildcard signature (either type
	*  or creator) in addSignature().
	**/
	public static final String kTypeWildcard = "****";

	/**
	*  When passed to the method "selectionLogic()" this constant
	*  indicates that the filter should return matches to either
	*  one of the MacOS signatures OR one of the file suffixes.
	**/
	public static final int kOR = 0;

	/**
	*  When passed to the method "selectionLogic()" this constant
	*  indicates that the filter should only return matches to
	*  both the MacOS signatures AND the file suffixes.  The file
	*  would have to have one of the MacOS signatures AND one
	*  of the provided suffixes to be returned.
	**/
	public static final int kAND = 1;

	/**
	*  When passed to the method "selectionLogic()" this constant
	*  indicates that the filter should consider ONLY the
	*  MacOS signature type of the file.  The suffix is ignored.
	**/
	public static final int kMacOSOnly = 2;

	/**
	*  When passed to the method "selectionLogic()" this constant
	*  indicates that the filter should consider ONLY the
	*  suffix of the file.  The MacOS signature is ignored.
	**/
	public static final int kSuffixOnly = 3;

	private static final int CREATOR = 0;

	private static final int TYPE = 1;

	/**
	*  The current selection logic.
	**/
	private int logic = kOR;

	/**
	*  This collection contains MacOS file signatures (creator + type).
	**/
	private final Vector theSignatures = new Vector();

	/**
	*  This collection contains optional file suffixes.  Suffix is
	*  stored in all CAPS.
	**/
	private final Vector theSuffixes = new Vector();

	/**
	*  Indicates if this object is running on a machine that is running
	*  any version of MacOS (8/9/X).
	**/
	private final boolean isMacOS = System.getProperty("mrj.version") != null;
	

	/**
	*  Called to determine if a given file should be shown in a file
	*  dialog or not.
	**/
	public boolean accept( File dir, String name ) {
		boolean retVal = false;
		File fullPath = new File( dir, name );

		if ( isMacOS ) {
			// We are on a Mac, so check both MacOS signature and suffix
			// depending on the selection logic.
			if ( logic == kOR || logic == kAND ) {
				boolean sigMatch = testSignatures( fullPath );
				if ( logic == kOR )
					retVal = sigMatch || testSuffixes( fullPath );
				else
					retVal = sigMatch && testSuffixes( fullPath );
				
			} else {
				if ( logic == kMacOSOnly )
					retVal = testSignatures( fullPath );
				else
					retVal = testSuffixes( fullPath );
			}
			
		} else
			// This isn't a Mac, so we can only check suffixes, selection logic is ignored.
			retVal = testSuffixes( fullPath );
		
		return retVal;
	}

	/**
	*  Test the file's MacOS signatures to see if they match
	*  the requested patterns.
	**/
	private final boolean testSignatures( File fullPath ) {
		MRJOSType creator = null;
		MRJOSType type = null;

		// Extract the file's creator and type.
		try  {
		
			creator = MRJFileUtils.getFileCreator( fullPath );
			type = MRJFileUtils.getFileType( fullPath );
			
		} catch( java.io.IOException ioe ) {
			return false;
		}

		// Test each file signature first (signatures override suffixes on the Mac).
		Enumeration enumer = theSignatures.elements();
		MRJOSType[] aSignature = null;
		while ( enumer.hasMoreElements() ) {
			aSignature = (MRJOSType[]) enumer.nextElement();
			MRJOSType WILDCARD = new MRJOSType( kTypeWildcard );
			
			// Test file type only
			if ( aSignature[CREATOR].equals( WILDCARD ) && type.equals( aSignature[TYPE] ) )
				return true;
			

			// Test creator only
			if ( creator.equals( aSignature[CREATOR] ) && aSignature[TYPE].equals( WILDCARD ) )
				return true;
			
			
			// Test both creator and file type				
			if ( creator.equals( aSignature[CREATOR] ) && type.equals( aSignature[TYPE] ) )
				return true;
			
		}

		return false;
	}

	/**
	*  Test the file's suffix to see if it matches the requested
	*  patterns.
	**/
	private final boolean testSuffixes( File fullPath ) {
		String suffix = getSuffix( fullPath.getName() );
		Enumeration enumer = theSuffixes.elements();
		String aSuffix = null;
		while ( enumer.hasMoreElements() ) {
			aSuffix = (String) enumer.nextElement();
			if ( suffix.equals( aSuffix ) ) {
				return true;
			}
		}

		return false;
	}

	/**
	*  Add a MacOS file signature (creator + type) to the list of
	*  signatures that this filter will recognize.
	*
	*  @param inCreator  The MacOS creator type to filter.
	*  @param inType     The MacOS file type to filter.
	**/
	public void addSignature( String inCreator, String inType ) {
		if ( isMacOS ) {
			MRJOSType[] aSignature = new MRJOSType [ 2 ];
			aSignature[CREATOR] = new MRJOSType( inCreator );
			aSignature[TYPE] = new MRJOSType( inType );
			theSignatures.addElement( aSignature );
		}
	}

	/**
	*  Add a suffix to the list of suffixes that this filter will
	*  recognize.
	*
	*  @param inSuffix  The new suffix to add to this filter.
	**/
	public void addSuffix( String inSuffix ) {
		String suffix = inSuffix;
		if ( suffix.charAt( 0 ) == '.' )
			suffix = suffix.substring( 1 );
		
		theSuffixes.addElement( suffix.toUpperCase() );
	}

	/**
	*  Method that returns the suffix of a file given the
	*  file name.  The suffix is always returned in upper case.
	*
	*  @param   filename  The name of the file to extract the
	*                     suffix from.
	*  @returns The suffix of the given file name in upper case.
	**/
	public String getSuffix( String filename ) {
		String suffix = "";
		int i = filename.lastIndexOf( '.' );
		if ( i > 0 && i < filename.length() - 1 )
			suffix = filename.substring( i + 1 ).toUpperCase();
		
		return suffix;
	}

	/**
	*  <p> Sets the selection logic for this filter.  This allows you
	*      to decide how you want the filter to treat suffixes and
	*      MacOS signatures (do you want to return matches to both,
	*      or just one or just the other?).  The default is to return
	*      matches to either MacOS type or suffix (kOR).
	*  </p>
	*
	*  <p> If you are running on a platform other than MacOS, the 
	*      selection logic is ignored and only the suffix is used for
	*      selection.
	*  </p>
	*
	*  @param  option  The selection option you want used.  See the
	*                  public constants for this class to see options.
	**/
	public void selectionLogic( int option ) {
		if ( option < 0 )
			option = 0;
			
		else {
			if ( option > 3 )
				option = 0;
		}

		logic = option;
	}


}


