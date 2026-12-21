package worker.maintenance;

import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

public class DeleteMaintenanceWorker extends SwingWorker<Void, Void> {
	private final Callable<Void> deleteOperation;
	private final Runnable onSuccess;
	private final Consumer<Exception> onError;

	public DeleteMaintenanceWorker(Callable<Void> deleteOperation, Runnable onSuccess,
			Consumer<Exception> onError) {
		this.deleteOperation = Objects.requireNonNull(deleteOperation, "deleteOperation tidak boleh null");
		this.onSuccess = Objects.requireNonNull(onSuccess, "onSuccess tidak boleh null");
		this.onError = Objects.requireNonNull(onError, "onError tidak boleh null");
	}

	@Override
	protected Void doInBackground() throws Exception {
		return deleteOperation.call();
	}

	@Override
	protected void done() {
		try {
			get();
			onSuccess.run();
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			onError.accept(new Exception("Penghapusan data maintenance terhenti.", exception));
		} catch (ExecutionException exception) {
			Throwable cause = exception.getCause();
			onError.accept(cause instanceof Exception
					? (Exception) cause
					: new Exception("Gagal menghapus data maintenance.", cause));
		}
	}
}