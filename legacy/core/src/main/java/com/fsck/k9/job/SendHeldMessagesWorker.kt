package com.fsck.k9.job

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.fsck.k9.controller.MessagingController
import java.util.concurrent.TimeUnit
import net.thunderbird.feature.account.AccountId
import net.thunderbird.feature.account.AccountIdFactory
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Sends messages held back by "Undo send" even if the app was stopped in the meantime. */
class SendHeldMessagesWorker(
    context: Context,
    private val parameters: WorkerParameters,
) : Worker(context, parameters), KoinComponent {
    private val messagingController: MessagingController by inject()

    override fun doWork(): Result {
        val accountId = parameters.inputData.getString(KEY_ACCOUNT_ID) ?: return Result.success()
        messagingController.sendPendingMessages(AccountIdFactory.of(accountId), null)
        return Result.success()
    }

    companion object {
        private const val KEY_ACCOUNT_ID = "account"
        private const val EXTRA_DELAY_SECONDS = 20L

        @JvmStatic
        fun schedule(context: Context, accountId: AccountId, undoSeconds: Int) {
            val request = OneTimeWorkRequestBuilder<SendHeldMessagesWorker>()
                .setInitialDelay(undoSeconds + EXTRA_DELAY_SECONDS, TimeUnit.SECONDS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setInputData(workDataOf(KEY_ACCOUNT_ID to accountId.toString()))
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork("send-held-$accountId", ExistingWorkPolicy.REPLACE, request)
        }
    }
}
