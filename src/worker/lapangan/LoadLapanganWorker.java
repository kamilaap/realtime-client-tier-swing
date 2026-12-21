package worker.lapangan;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

import model.Lapangan;

public class LoadLapanganWorker extends SwingWorker<List<Lapangan>, Void> {
	private final Callable<List<Lapangan>> loadOperation;
	private final Consumer<List<Lapangan>> onSuccess;
	private final Consumer<Exception> onError;

	public LoadLapanganWorker(Callable<List<Lapangan>> loadOperation,
			Consumer<List<Lapangan>> onSuccess, Consumer<Exception> onError) {
		this.loadOperation = Objects.requireNonNull(loadOperation, "loadOperation tidak boleh null");
		this.onSuccess = Objects.requireNonNull(onSuccess, "onSuccess tidak boleh null");
		this.onError = Objects.requireNonNull(onError, "onError tidak boleh null");
	}

	@Override
	protected List<Lapangan> doInBackground() throws Exception {
		return loadOperation.call();
	}

	@Override
	protected void done() {
		try {
			onSuccess.accept(get());
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			onError.accept(new Exception("Pemuatan data lapangan terhenti.", exception));
		} catch (ExecutionException exception) {
			onError.accept(asException(exception.getCause()));
		}
	}

	private Exception asException(Throwable cause) {
		return cause instanceof Exception
				? (Exception) cause
				: new Exception("Gagal memuat data lapangan.", cause);
	}
}
