package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.JsonTypeSchemaListVO;
import com.secrab.na.vo.JsonTypeSchemaVO;
import com.secrab.na.vo.JsonTypeUriVO;
//import com.secrab.na.vo.JsonTypeSchemaListVO;


@Repository("com.secrab.na.mapper.na.JsonTypeSchemaMapper")
public interface JsonTypeSchemaMapper {
	public List<JsonTypeSchemaVO> selectJsonSchemaParameterVersionIdx(JsonTypeSchemaListVO version_idx) throws Exception;
	public List<JsonTypeUriVO> selectVersionIdxJsonUri(String version_idx)throws Exception;
	public int selectJsonSchemaCnt(int version_idx) throws Exception;
	public List<JsonTypeUriVO> selectUriFromJsonTypeSchema(int url_key) throws Exception;
	public void insertJsonTypeSchema(Map<String, Object> jsonSchema_info);
	List<JsonTypeSchemaVO> selectJsonSchemaModifyViewer(Map<String, Object> schema_list) throws Exception;
	List<JsonTypeSchemaVO> selectJsonSchemaListByVersionIdx(Map<String, Object> schema_list) throws Exception;
	List<JsonTypeSchemaVO> selectJsonSchemaListByVersionIdx2(String schema_version_idx) throws Exception;
	List<JsonTypeSchemaVO> selectJsonSchemaAllList() throws Exception;
	public String getJsonSchema(String idx) throws Exception;
	public void uptJsonSchemaData(Map<String, Object> jsonSchemaData);
	public void delJsonSchema(Map<String, Object> jsonSchemaData);
	public String selectJsonTypeUri_key(String urlPath) throws Exception;
	public String selectIdxJsonTypeUri_key(String idx) throws Exception;
	public int getJsonUriKey(int idx);
}
