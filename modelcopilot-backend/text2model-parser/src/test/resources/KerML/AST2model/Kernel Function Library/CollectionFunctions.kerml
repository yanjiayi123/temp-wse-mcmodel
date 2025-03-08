standard library package CollectionFunctions {
	doc
	/*
	 * This package defines functions on Collections (as defined in the Collections package). 
	 * For functions on general sequences of values, see the SequenceFunctions package.
	 */

	datatype Boolean;
	abstract function reduce;
	abstract function '*';
    datatype String;
	abstract classifier Anything;
    function equals;
    function includes;
    function exists;
    abstract datatype Collection{
        feature elements[0..*] nonunique;
    }
    datatype Positive;
        datatype Array :> OrderedCollection {
        	doc
    	    /*
    	     * An Array is a fixed size, multi-dimensional Collection of which the elements are nonunique and ordered.
    	     * Its dimensions specify how many dimensions the array has, and how many elements there are in each dimension.
    	     * The rank is equal to the number of dimensions. The flattenedSize is equal to the total number of elements
    	     * in the array.
    	     *
    	     * Feature elements is a flattened sequence of all elements of an Array and can be accessed by a tuple of indices.
    	     * The number of indices is equal to rank. The elements are packed according to row-major convention, as in the C programming language.
    	     *
    	     * The elements of an Array can be assessed by a tuple of indices. The number of indices in such tuple is equal to rank.
    		 * The packing of the elements, i.e. the flattened representation, follows the row-major convention,
    		 * as in the C programming language.
    		 *
    		 * Note 1. Feature dimensions may be empty, which denotes a zero dimensional array, allowing an Array to collapse to a single element.
    		 * This is useful to allow for specialization of an Array into a type restricted to represent a scalar.
    		 * The flattenedSize of a zero dimensional array is 1.
    		 *
    		 * Note 2: An Array can represent the generalized mathematical concept of an infinite matrix of any rank, i.e. not limited to rank two.
    	     */

            feature dimensions: Positive[0..*] ordered nonunique {
            	doc
           		/* Feature `dimensions` defines the N-dimensional shape of the Array
                 * The alternative name `shape` (as used in many programming languages) is not used as it would interfere with a geometric shape feature.
     			 */
            }
            feature rank: Natural[1] = size(dimensions);
            feature flattenedSize: Positive[1] = dimensions->reduce '*' ?? 1;
            inv { flattenedSize == size(elements) }
        }
    abstract datatype OrderedCollection :> Collection {
        	doc
    		/*
    		 * OrderedCollection is the abstract supertype for all ordered collection types.
    		 */

    		feature elements[0..*] ordered nonunique :>> Collection::elements;
        }
    abstract function 'not';
    abstract function 'xor';
    abstract function '|' ;
    abstract function '&';
    abstract function '==';
    abstract function '#';
    function size;
    function isEmpty;
    function notEmpty;
    datatype Natural;
    function head;
    function tail;
    function last;

	
	function '==' specializes '==' { in col1: Collection[0..1]; in col2: Collection[0..1];
		return : Boolean[1] = col1.elements->equals(col2.elements);
	}
	
	function size { in col: Collection[1];
		return : Natural[1] = size(col.elements);
	}
	
	function isEmpty { in col: Collection[1]; 
		return : Boolean[1] = isEmpty(col.elements);
	}
	
	function notEmpty { in col: Collection[1]; 
		return : Boolean[1] = notEmpty(col.elements);
	}
	
	function contains { in col: Collection[1]; in values: Anything[*];
		return : Boolean[1] = col.elements->includes(values);
	}
	
	function containsAll { in col1: Collection[1]; in col2: Collection[2]; 
		return : Boolean[1] = contains(col1, col2.elements);
	}	
	
	function head { in col: OrderedCollection[1]; 
		return : Anything[0..1] = head(col.elements);
	}
	
	function tail { in col: OrderedCollection[1]; 
		return : Anything[0..*] ordered nonunique = tail(col.elements);
	}
	
	function last { in col: OrderedCollection[1]; 
		return : Anything[0..1] = last(col.elements);
	}
	
	function '#' specializes '#' { in col: OrderedCollection[1]; in index: Positive[1];
		// Cast ensures this function is not called recursively if the elements of col are OrderedCollections.
		return : Anything[0..1] = (col.elements as Anything)#(index);
	}
	
	function 'array#' specializes '#' { in arr: Array[1]; in indexes: Positive[n] ordered nonunique;
		private feature n : Natural[1] = arr.rank;
		
		// Assumes row-major ordering for elements.
		private function index { in arr: Array[1]; i : Natural; indexes : Positive[1..*];
			if i <= 1? indexes#(1) else arr.dimensions#(i) * (index(arr, i-1, indexes) - 1) + indexes#(i)
		}
		
		return : Anything[0..1] =
			if n == 0 or (1..n)->exists {in i; indexes#(i) > arr.dimensions#(i)}? null 
			else arr.elements#(index(arr, n, indexes));
	}	
}
