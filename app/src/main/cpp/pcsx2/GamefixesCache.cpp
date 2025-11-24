// SPDX-FileCopyrightText: 2002-2025 PCSX2 Dev Team
// SPDX-License-Identifier: GPL-3.0+

#include "GamefixesCache.h"
#include "Config.h"

namespace GamefixesCache
{
	// Cache dos gamefixes mais usados em hot paths
	bool s_vuAddSubHack = false;
	bool s_vuOverflowHack = false;
	bool s_fpuMulHack = false;
	bool s_xgKickHack = false;
	bool s_eeTimingHack = false;
	bool s_instantDMAHack = false;
	bool s_vifFifoHack = false;
	bool s_vif1StallHack = false;
	bool s_gifFifoHack = false;
	bool s_dmaBusyHack = false;
	bool s_ophFlagHack = false;
	bool s_skipMPEGHack = false;
	bool s_fullVU0SyncHack = false;

	void UpdateCache()
	{
		s_vuAddSubHack = EmuConfig.Gamefixes.VuAddSubHack;
		s_vuOverflowHack = EmuConfig.Gamefixes.VUOverflowHack;
		s_fpuMulHack = EmuConfig.Gamefixes.FpuMulHack;
		s_xgKickHack = EmuConfig.Gamefixes.XgKickHack;
		s_eeTimingHack = EmuConfig.Gamefixes.EETimingHack;
		s_instantDMAHack = EmuConfig.Gamefixes.InstantDMAHack;
		s_vifFifoHack = EmuConfig.Gamefixes.VIFFIFOHack;
		s_vif1StallHack = EmuConfig.Gamefixes.VIF1StallHack;
		s_gifFifoHack = EmuConfig.Gamefixes.GIFFIFOHack;
		s_dmaBusyHack = EmuConfig.Gamefixes.DMABusyHack;
		s_ophFlagHack = EmuConfig.Gamefixes.OPHFlagHack;
		s_skipMPEGHack = EmuConfig.Gamefixes.SkipMPEGHack;
		s_fullVU0SyncHack = EmuConfig.Gamefixes.FullVU0SyncHack;
	}

	void Initialize()
	{
		UpdateCache();
	}
}

