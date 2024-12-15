package server.api;

import commons.Note;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;
import server.database.NoteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class TestNoteRepository implements NoteRepository {
    public final List<String> calledMethods = new ArrayList<>();
    @Override
    public void flush() {
        calledMethods.add("flush");
    }

    @Override
    public <S extends Note> S saveAndFlush(S entity) {
        calledMethods.add("saveAndFlush");
        return null;
    }

    @Override
    public <S extends Note> List<S> saveAllAndFlush(Iterable<S> entities) {
        calledMethods.add("saveAllAndFlush");
        return List.of();
    }

    @Override
    public void deleteAllInBatch(Iterable<Note> entities) {
        calledMethods.add("deleteAllInBatch");
    }

    @Override
    public void deleteAllByIdInBatch(Iterable<Long> longs) {
        calledMethods.add("deleteAllByIdInBatch");
    }

    @Override
    public void deleteAllInBatch() {
        calledMethods.add("deleteAllInBatch");
    }

    @Override
    public Note getOne(Long aLong) {
        calledMethods.add("getOne");
        return null;
    }

    @Override
    public Note getById(Long aLong) {
        calledMethods.add("getById");
        return null;
    }

    @Override
    public Note getReferenceById(Long aLong) {
        calledMethods.add("getReferenceById");
        return null;
    }

    @Override
    public <S extends Note> List<S> findAll(Example<S> example) {
        calledMethods.add("findAll");
        return List.of();
    }

    @Override
    public <S extends Note> List<S> findAll(Example<S> example, Sort sort) {
        calledMethods.add("findAll");
        return List.of();
    }

    @Override
    public <S extends Note> List<S> saveAll(Iterable<S> entities) {
        calledMethods.add("saveAll");
        return List.of();
    }

    @Override
    public List<Note> findAll() {
        calledMethods.add("findAll");
        return List.of();
    }

    @Override
    public List<Note> findAllById(Iterable<Long> longs) {
        calledMethods.add("findAllById");
        return List.of();
    }

    @Override
    public <S extends Note> S save(S entity) {
        calledMethods.add("save");
        return null;
    }

    @Override
    public Optional<Note> findById(Long aLong) {
        calledMethods.add("findById");
        return Optional.empty();
    }

    @Override
    public boolean existsById(Long aLong) {
        calledMethods.add("existsById");
        return false;
    }

    @Override
    public long count() {
        calledMethods.add("count");
        return 0;
    }

    @Override
    public void deleteById(Long aLong) {
        calledMethods.add("deleteById");
    }

    @Override
    public void delete(Note entity) {
        calledMethods.add("save");
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> longs) {
        calledMethods.add("deleteAllById");
    }

    @Override
    public void deleteAll(Iterable<? extends Note> entities) {
        calledMethods.add("deleteAll");
    }

    @Override
    public void deleteAll() {
        calledMethods.add("deleteAll");
    }

    @Override
    public List<Note> findAll(Sort sort) {
        calledMethods.add("findAll");
        return List.of();
    }

    @Override
    public Page<Note> findAll(Pageable pageable) {
        calledMethods.add("findAll");
        return null;
    }

    @Override
    public <S extends Note> Optional<S> findOne(Example<S> example) {
        calledMethods.add("findOne");
        return Optional.empty();
    }

    @Override
    public <S extends Note> Page<S> findAll(Example<S> example, Pageable pageable) {
        calledMethods.add("findAll");
        return null;
    }

    @Override
    public <S extends Note> long count(Example<S> example) {
        calledMethods.add("count");
        return 0;
    }

    @Override
    public <S extends Note> boolean exists(Example<S> example) {
        calledMethods.add("exists");
        return false;
    }

    @Override
    public <S extends Note, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        calledMethods.add("findBy");
        return null;
    }

    @Override
    public Optional<Note> findByTitle(String title) {
        calledMethods.add("findByTitle");
        return Optional.empty();
    }

    @Override
    public Optional<Long> getMaxId() {
        calledMethods.add("getMaxId");
        return Optional.empty();
    }

    @Override
    public List<Note> findByTitleContaining(String title) {
        calledMethods.add("findByTitleContaining");
        return null;
    }

    @Override
    public List<Note> findByTextContaining(String text) {
        calledMethods.add("findByTextContaining");
        return null;
    }
}
