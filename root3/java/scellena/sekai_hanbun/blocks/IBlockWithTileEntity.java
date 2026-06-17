package scellena.sekai_hanbun.blocks;

import net.minecraft.tileentity.TileEntity;

public interface IBlockWithTileEntity {

    Class<? extends TileEntity> getTileEntity();
    String getTileEntityName();

}
