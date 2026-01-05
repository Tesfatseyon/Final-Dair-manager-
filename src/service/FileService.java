package service;

import javafx.concurrent.Task;
import model.DiaryEntry;
import model.DiaryRepository;

import java.io.IOException;
import java.util.List;

public class FileService {

    public Task<Void> loadAllAsync(DiaryRepository repo) {
        return new Task<>() {
            @Override
            protected Void call() throws Exception {
                repo.loadAll();
                return null;
            }
        };
    }

    public Task<DiaryEntry> createAsync(DiaryRepository repo, String title) {
        return new Task<>() {
            @Override
            protected DiaryEntry call() throws Exception {
                return repo.createNew(title);
            }
        };
    }

    public Task<Void> saveAsync(DiaryRepository repo, DiaryEntry entry) {
        return new Task<>() {
            @Override
            protected Void call() throws Exception {
                repo.save(entry);
                return null;
            }
        };
    }

    public Task<Void> deleteAsync(DiaryRepository repo, DiaryEntry entry) {
        return new Task<>() {
            @Override
            protected Void call() throws Exception {
                repo.delete(entry);
                return null;
            }
        };
    }

    public Task<List<DiaryEntry>> searchAsync(DiaryRepository repo, String query) {
        return new Task<>() {
            @Override
            protected List<DiaryEntry> call() throws Exception {
                return repo.search(query);
            }
        };
    }

    public void run(Task<?> task) {
        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }
}
