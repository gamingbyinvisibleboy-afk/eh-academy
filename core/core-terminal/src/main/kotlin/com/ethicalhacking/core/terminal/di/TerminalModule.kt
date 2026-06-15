package com.ethicalhacking.core.terminal.di

import com.ethicalhacking.core.terminal.TerminalConnectionRegistry
import com.ethicalhacking.core.terminal.ssh.SshConnectionFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TerminalModule {

    @Provides
    @Singleton
    fun provideConnectionRegistry(): TerminalConnectionRegistry {
        TerminalConnectionRegistry.register(
            SshConnectionFactory(),
            // Future: DockerConnectionFactory(), CloudLabConnectionFactory()
        )
        return TerminalConnectionRegistry
    }
}
