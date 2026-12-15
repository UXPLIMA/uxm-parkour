package com.uxplima.parkour.application.port;

import java.util.List;

import com.uxplima.parkour.domain.BlockPosition;
import com.uxplima.parkour.domain.CourseBlock;

public interface CourseBlocks {

    void placeAll(String world, List<CourseBlock> blocks);

    void removeAll(String world, List<BlockPosition> positions);
}
