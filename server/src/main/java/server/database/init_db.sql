-- Create the File table
CREATE TABLE File (
                      File_ID LONG AUTO_INCREMENT PRIMARY KEY,
                      Name VARCHAR(255),
                      URL VARCHAR(2083),
                      Type VARCHAR(50)
);

-- Create the Note table
CREATE TABLE Note (
                      Note_ID LONG AUTO_INCREMENT PRIMARY KEY,
                      Title VARCHAR(255),
                      Text TEXT
);

-- Create the Note Collection table
CREATE TABLE Note_Collection (
                                 Col_ID LONG AUTO_INCREMENT PRIMARY KEY,
                                 Title VARCHAR(255),
                                 Text TEXT
);

-- Create the Tag table
CREATE TABLE Tag (
                     Tag_ID LONG AUTO_INCREMENT PRIMARY KEY,
                     Name VARCHAR(255)
);

-- Create the l_note_contains_file linking table
CREATE TABLE l_note_contains_file (
                                      Note_ID LONG,
                                      File_ID LONG,
                                      PRIMARY KEY (Note_ID, File_ID),
                                      FOREIGN KEY (Note_ID) REFERENCES Note(Note_ID) ON DELETE CASCADE,
                                      FOREIGN KEY (File_ID) REFERENCES File(File_ID) ON DELETE CASCADE
);

-- Create the l_collection_contains_note linking table
CREATE TABLE l_collection_contains_note (
                                            Col_ID LONG,
                                            Note_ID LONG,
                                            PRIMARY KEY (Col_ID, Note_ID),
                                            FOREIGN KEY (Col_ID) REFERENCES Note_Collection(Col_ID) ON DELETE CASCADE,
                                            FOREIGN KEY (Note_ID) REFERENCES Note(Note_ID) ON DELETE CASCADE
);

-- Create the l_note_has_tag linking table
CREATE TABLE l_note_has_tag (
                                Note_ID LONG,
                                Tag_ID LONG,
                                PRIMARY KEY (Note_ID, Tag_ID),
                                FOREIGN KEY (Note_ID) REFERENCES Note(Note_ID) ON DELETE CASCADE,
                                FOREIGN KEY (Tag_ID) REFERENCES Tag(Tag_ID) ON DELETE CASCADE
);