# itinerary-prettifier

Command line tool that reads a text itinerary file, prettifies it for customers, and writes the result to an output file.

## Features
- Converts vertical whitespace (`\r`, `\f`, `\v`) into `\n`
- Trims excessive blank lines (no more than one consecutive blank line)
- Replaces airport codes:
  - `#IATA` (3 letters) -> airport name
  - `##ICAO` (4 letters) -> airport name
  - If code is not found, it is left unchanged
- Formats date/time tokens:
  - `D(ISO_OFFSET_DATETIME)` -> `dd MMM yyyy`
  - `T24(ISO_OFFSET_DATETIME)` -> `HH:mm (±HH:MM)` (Zulu `Z` -> `+00:00`)
  - `T12(ISO_OFFSET_DATETIME)` -> `hh:mma (±HH:MM)` (Zulu `Z` -> `+00:00`)
  - Malformed tokens are left unchanged

## Build
```
javac -d build Prettifier.java io/*.java text/*.java airport/*.java
```

## Usage
```
java -cp build Prettifier input.txt output.txt airport-lookup.csv
```

## Help flag:
```
java Prettifier -h
```

## Error handling

* Wrong number of arguments -> prints usage
* Missing input file -> prints Input not found
* Missing airport lookup file -> prints Airport lookup not found
* Malformed airport lookup -> prints Airport lookup malformed
* In any case of an error, the output file is not created or overwritten.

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