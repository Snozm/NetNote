package commons;

import java.util.Objects;

public class Reference {


        private Note note;
        private String link;

        public Reference(Note note){
                this.note = note;
                link = "<a href=\"https://server.nl/api/notes/" + note.getId() + ">" + note.getTitle() + "</a>";
        }

        public Note getNote() {
                return note;
        }

        public void setNote(Note note) {
                this.note = note;
        }

        public String getLink() {
                return link;
        }

        public void setLink(String link) {
                this.link = link;
        }

        @Override
        public boolean equals(Object o) {
                if (this == o) return true;
                if (o == null || getClass() != o.getClass()) return false;
                Reference reference = (Reference) o;
                return Objects.equals(note, reference.note) && Objects.equals(link, reference.link);
        }

        @Override
        public int hashCode() {
                return Objects.hash(note, link);
        }
}
