package com.secrab.na.mapper.na;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.TableEventSyncVO;
import com.secrab.na.vo.TableEventSyncListVO;


@Repository("com.secrab.na.mapper.na.TableEventSyncMapper")
public interface TableEventSyncMapper {
	public List<TableEventSyncVO> selectTableEventSync(TableEventSyncListVO vo) throws Exception;
	public int selectTableEventSyncCnt(TableEventSyncListVO vo) throws Exception;
	public List<TableEventSyncVO> selectTableEventSyncExcel(TableEventSyncListVO vo) throws Exception;
}
