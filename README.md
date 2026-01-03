# itinerary-prettifier

A command line tool that reads a text-based flight itinerary, prettifies it for customers, and writes the result to an output file.

The tool converts administrator-oriented itinerary data into a more human-readable format by replacing airport codes, formatting dates and times, and cleaning up whitespace.

---

## Features
### Whitespace handling
- Converts vertical whitespace characters (`\r`, `\f`, `\v`) into standard new-line characters (`\n`)
- Trims excessive blank lines so that there are **no more than one blank line in a row**

### Airport code conversion
- Replaces airport codes using a CSV lookup file:
  - `#IATA` (3-letter code) → airport name
  - `##ICAO` (4-letter code) → airport name
  - `*#IATA` → city (municipality) name
  - `*##ICAO` → city (municipality) name
- If an airport code is not found in the lookup file, it is left unchanged
- Airport code lookup is **case-insensitive**
- Supports **dynamic column order** in the airport lookup CSV (columns may appear in any order)

### Date and time formatting
- Converts ISO 8601 offset date/time tokens into customer-friendly formats:
  - `D(ISO_OFFSET_DATETIME)` → `dd MMM yyyy`
  - `T24(ISO_OFFSET_DATETIME)` → `HH:mm (±HH:MM)`
  - `T12(ISO_OFFSET_DATETIME)` → `hh:mma (±HH:MM)`
- Zulu time (`Z`) is formatted as `(+00:00)`
- Malformed or unsupported tokens are left unchanged

---
## Build
Compile all source files and place `.class` files into the `build/` directory:
```
javac -d build Prettifier.java io/*.java text/*.java airport/*.java
```

## Usage
Run the program with the following arguments:
```
java -cp build Prettifier input.txt output.txt airport-lookup.csv
```

## Help flag:
To display usage instructions:
```
java Prettifier -h
```

## Error handling
The program handles errors gracefully and prints clear messages:
* Wrong number of arguments -> prints usage
* Missing input file -> prints Input not found
* Missing airport lookup file -> prints Airport lookup not found
* Malformed airport lookup -> prints Airport lookup malformed
In any case of an error, the output file is not created or overwritten.

## Example

Input:
```
Flight from #LAX to ##EGLL
Date: D(2007-04-05T12:30-02:00)
Time: T24(2007-04-05T12:30Z)
```
Output (example):
```
Flight from Los Angeles International Airport to London Heathrow Airport
Date: 05 Apr 2007
Time: 12:30 (+00:00)
```

## Notes

* Airport lookup data is loaded at runtime and must not be hard-coded
* The program is designed to be readable and maintainable, with logic split across multiple packages (io, text, airport)