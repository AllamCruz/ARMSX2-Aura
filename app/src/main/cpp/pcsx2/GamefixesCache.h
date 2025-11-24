// SPDX-FileCopyrightText: 2002-2025 PCSX2 Dev Team
// SPDX-License-Identifier: GPL-3.0+

#pragma once

// Cache de gamefixes para otimização de hot paths
// Evita acessos repetidos a EmuConfig.Gamefixes.* em loops críticos
// Cache é atualizado automaticamente quando configuração muda

namespace GamefixesCache
{
	// Cache dos gamefixes mais usados em hot paths
	// Valores são atualizados via UpdateCache() quando config muda
	extern bool s_vuAddSubHack;
	extern bool s_vuOverflowHack;
	extern bool s_fpuMulHack;
	extern bool s_xgKickHack;
	extern bool s_eeTimingHack;
	extern bool s_instantDMAHack;
	extern bool s_vifFifoHack;
	extern bool s_vif1StallHack;
	extern bool s_gifFifoHack;
	extern bool s_dmaBusyHack;
	extern bool s_ophFlagHack;
	extern bool s_skipMPEGHack;
	extern bool s_fullVU0SyncHack;

	// Atualiza o cache com valores atuais de EmuConfig
	// Deve ser chamado quando configuração de gamefixes muda
	void UpdateCache();

	// Inicializa o cache (chamado na inicialização)
	void Initialize();
}

