package worker.lapangan;

import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

import javax.swing.SwingWorker;

import java.util.function.Consumer;

public class SaveLapanganWorker extends SwingWorker<Void, Void> {
	private final Callable<Void> saveOperation;
	private final Runnable onSuccess;
	private final Consumer<Exception> onError;

	public SaveLapanganWorker(Callable<Void> saveOperation, Runnable onSuccess,
			Consumer<Exception> onError) {
		this.saveOperation = Objects.requireNonNull(saveOperation, "saveOperation tidak boleh null");
		this.onSuccess = Objects.requireNonNull(onSuccess, "onSuccess tidak boleh null");
		this.onError = Objects.requireNonNull(onError, "onError tidak boleh null");
	}

	@Override
	protected Void doInBackground() throws Exception {
		return saveOperation.call();
	}

	@Override
	protected void done() {
		try {
			get();
			onSuccess.run();
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			onError.accept(new Exception("Penyimpanan data lapangan terhenti.", exception));
		} catch (ExecutionException exception) {
			onError.accept(asException(exception.getCause()));
		}
	}

	private Exception asException(Throwable cause) {
		return cause instanceof Exception
				? (Exception) cause
				: new Exception("Gagal menyimpan data lapangan.", cause);
	}
}
