package com.example.rentdavao.auth;

import android.content.Context;
import android.os.CancellationSignal;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.ClearCredentialException;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;

import com.example.rentdavao.R;
import com.example.rentdavao.util.FirebaseRefs;
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import java.util.concurrent.Executor;
public final class GoogleAuthHelper {

    private static final String TAG = "GoogleAuthHelper";

    public interface Callback {
        void onSuccess();

        void onCancelled();

        void onError();
    }

    private GoogleAuthHelper() {
    }

    /** Shows Google's account picker, then logs the chosen account in to Firebase. */
    public static void signIn(AppCompatActivity activity, Callback callback) {
        GetSignInWithGoogleOption option = new GetSignInWithGoogleOption.Builder(
                activity.getString(R.string.default_web_client_id)).build();
        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build();

        CredentialManager.create(activity).getCredentialAsync(
                activity,
                request,
                new CancellationSignal(),
                ContextCompat.getMainExecutor(activity),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse response) {
                        signInToFirebase(activity, response.getCredential(), callback);
                    }

                    @Override
                    public void onError(@NonNull GetCredentialException e) {
                        if (e instanceof GetCredentialCancellationException) {
                            callback.onCancelled();
                        } else {
                            Log.w(TAG, "Could not get a Google credential", e);
                            callback.onError();
                        }
                    }
                });
    }

    private static void signInToFirebase(
            AppCompatActivity activity, Credential credential, Callback callback) {
        if (!(credential instanceof CustomCredential)
                || !GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                .equals(credential.getType())) {
            Log.w(TAG, "Unexpected credential type: " + credential.getType());
            callback.onError();
            return;
        }

        String idToken = GoogleIdTokenCredential.createFrom(credential.getData()).getIdToken();
        AuthCredential firebaseCredential = GoogleAuthProvider.getCredential(idToken, null);

        FirebaseAuth.getInstance().signInWithCredential(firebaseCredential)
                .addOnCompleteListener(activity, task -> {
                    FirebaseUser user = task.isSuccessful() ? task.getResult().getUser() : null;
                    if (user == null) {
                        Log.w(TAG, "Firebase rejected the Google login", task.getException());
                        callback.onError();
                        return;
                    }
                    FirebaseRefs.createUserProfileIfMissing(user)
                            .addOnCompleteListener(activity, profileTask -> {
                                if (profileTask.isSuccessful()) {
                                    callback.onSuccess();
                                } else {
                                    Log.w(TAG, "Could not save the profile",
                                            profileTask.getException());
                                    callback.onError();
                                }
                            });
                });
    }

    /** Logs out of Firebase and clears Google's remembered account, then runs onDone. */
    public static void signOut(Context context, Runnable onDone) {
        FirebaseAuth.getInstance().signOut();
        Executor mainThread = ContextCompat.getMainExecutor(context);
        CredentialManager.create(context).clearCredentialStateAsync(
                new ClearCredentialStateRequest(),
                new CancellationSignal(),
                mainThread,
                new CredentialManagerCallback<Void, ClearCredentialException>() {
                    @Override
                    public void onResult(Void result) {
                        onDone.run();
                    }

                    @Override
                    public void onError(@NonNull ClearCredentialException e) {
                        Log.w(TAG, "Could not clear the Google account", e);
                        onDone.run();
                    }
                });
    }
}
