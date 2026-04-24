# Media Library BSON Project

This project implements assignment 3, "Object Serialization".

Variant calculation:
- Student number in group: `9`
- Formula: `(9 MOD 5) + 1 = 5`
- Serialization format: `BSON`

## Subject Area

The selected subject area is a media library.

Class hierarchy:
- `MediaItem`
- `PrintedItem extends MediaItem`
- `DigitalItem extends MediaItem`
- `Book extends PrintedItem`
- `Magazine extends PrintedItem`
- `EBook extends DigitalItem`
- `AudioBook extends DigitalItem`

The hierarchy contains 7 classes.

## Functional Requirements

The Swing interface supports:
- adding items to the list;
- editing item properties;
- removing items from the list;
- serializing the list to a `.bson` file;
- deserializing the list from a `.bson` file.

## Extensibility

The application does not serialize classes through `if-else`, `switch-case`, or reflection.

Extensibility is implemented through:
- `ItemDescriptor` for concrete item types;
- `PropertyDefinition` for editable and serializable fields;
- `MediaCatalog` as the registry of available item descriptors.

To add a new class, create the class and register a new descriptor in the catalog. The UI, editor, and BSON serializer reuse the descriptor automatically.

## Project Structure

- `src/app/Main.java` - application entry point
- `src/app/domain` - class hierarchy of the subject area
- `src/app/catalog` - descriptors and editable property definitions
- `src/app/serialization` - list serializer
- `src/app/serialization/bson` - low-level BSON implementation
- `src/app/storage` - in-memory item storage
- `src/app/ui/swing` - graphical interface on Swing

## Build And Run

Compile:

```bash
javac -d out $(find src -name '*.java' -print)
```

Run:

```bash
java -cp out app.Main
```
