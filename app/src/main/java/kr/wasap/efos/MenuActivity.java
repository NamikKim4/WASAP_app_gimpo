package kr.wasap.efos;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.view.View.OnClickListener;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.StringTokenizer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import kr.wasap.efos.company.Config;
import kr.wasap.efos.company.JHelper;
import kr.wasap.efos.dao.SearchDAO;
import kr.wasap.efos.db.DbHelper;
import kr.wasap.efos.hanil.HanilListActivity;

public class MenuActivity extends Activity implements OnClickListener {
	public static MenuActivity activity;

	private static String _path = "/mnt/sdcard/WASAP/picture";
	private static String _savepath ="/mnt/sdcard/WASAP/picture/img.zip";

	private static String _Cpath = "/mnt/sdcard/WASAP/camera";
	private static String _saveCpath ="/mnt/sdcard/WASAP/camera/cmr.zip";
	@SuppressLint("HandlerLeak")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_menu);

		activity = this;

		findViewById(R.id.btnList).setOnClickListener(this);
		findViewById(R.id.btnSearch).setOnClickListener(this);
		findViewById(R.id.btnStatus).setOnClickListener(this);
		findViewById(R.id.btnUpdate).setOnClickListener(this);
		findViewById(R.id.btnfaq).setOnClickListener(this);			//✅FAQ버튼 추가
	}

	@Override
	public void onClick(View v) {
		switch (v.getId()) {
			//✅FAQ버튼 추가
			case R.id.btnfaq: {
				startActivity(new Intent(getApplicationContext(), FaqActivity.class));
				JHelper.Toast(activity, "자주들어오는 질문 리스트입니다.");
				break;
			}
			case R.id.btnList: {
				startActivity(new Intent(activity, HanilListActivity.class));
				break;
			}

			case R.id.btnSearch: {
				SearchDialog dialog = new SearchDialog(this);
				dialog.show();
				dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
					@Override
					public void onDismiss(DialogInterface dialog) {
						// 검색
						if (((SearchDialog) dialog).search) {
							dialog.dismiss();
							SearchDAO searchDAO = ((SearchDialog) dialog).searchDAO;
							Intent intent = new Intent(activity, HanilListActivity.class);
							intent.putExtra("searchDAO", searchDAO);
							startActivity(intent);
						}
					}
				});
				break;
			}

			case R.id.btnStatus:
				startActivity(new Intent(getApplicationContext(), StatusActivity.class));
				break;


			case R.id.btnUpdate:

				final String backupDBPath = Config.BACKUP_DB_OUTPUT_PATH();
				File backupDB = new File(backupDBPath);
				if (backupDB.exists()) {
					AlertDialog.Builder alert = new AlertDialog.Builder(this);
					alert.setTitle("자료 복사");
					alert.setMessage("기존에 데이터가 있습니다. 덮어쓰기 하시겠습니까?");
					alert.setPositiveButton("예", new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							try
							{
//								File f = new File("/mnt/sdcard/WASAP/picture/img.zip");
//								if (f.exists())
//								{
//									f.delete();
//								}
//								File c = new File("/mnt/sdcard/WASAP/camera/cmr.zip");
//								if (f.exists())
//								{
//									c.delete();
//								}
								DbHelper.exportDB(activity);
								//JHelper.Toast(activity, backupDBPath + "로 복사 되었습니다.");

//								JHelper.Toast(activity, "검침영상 압축중...");
//								zip(_path, _savepath,"f");
//
//								JHelper.Toast(activity, "카메라영상 압축중...");
//								zip(_Cpath, _saveCpath,"c");



							}
							catch (Exception ex)
							{
								ex.printStackTrace();
							}
						}
					});
					alert.setNegativeButton("아니오", new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							JHelper.Toast(activity, "다른장소로 이동후 다시시도해주세요.");
						}
					});
					alert.show();
				} else {
					DbHelper.exportDB(activity);
					JHelper.Toast(activity, backupDBPath + "로 복사 되었습니다.");
				}
				break;

		}
	}

	private static final int COMPRESSION_LEVEL = 8;
	private static final int BUFFER_SIZE = 1024 * 2;


	public static void zip(String sourcePath, String output, String str) throws Exception {

		// 압축 대상(sourcePath)이 디렉토리나 파일이 아니면 리턴한다.
		File sourceFile = new File(sourcePath);
		if (!sourceFile.isFile() && !sourceFile.isDirectory()) {
			throw new Exception("압축 대상의 파일을 찾을 수가 없습니다.");
		}

		FileOutputStream fos = null;
		BufferedOutputStream bos = null;
		ZipOutputStream zos = null;

		try {
			fos = new FileOutputStream(output); // FileOutputStream
			bos = new BufferedOutputStream(fos); // BufferedStream
			zos = new ZipOutputStream(bos); // ZipOutputStream
			zos.setLevel(COMPRESSION_LEVEL); // 압축 레벨 - 최대 압축률은 9, 디폴트 8

			zipEntry(sourceFile, sourcePath, zos,str); // Zip 파일 생성
			zos.finish(); // ZipOutputStream finish
		} finally {
			if (zos != null) {
				zos.close();
			}
			if (bos != null) {
				bos.close();
			}
			if (fos != null) {
				fos.close();
			}
		}
	}


	private static void zipEntry(File sourceFile, String sourcePath, ZipOutputStream zos, String str) throws Exception {
		// sourceFile 이 디렉토리인 경우 하위 파일 리스트 가져와 재귀호출
		if (sourceFile.isDirectory())
		{
			if (sourceFile.getName().equalsIgnoreCase(".metadata"))
			{ // .metadata 디렉토리 return
				return;
			}
			File[] fileArray = sourceFile.listFiles(); // sourceFile 의 하위 파일 리스트
			File f = new File("/mnt/sdcard/WASAP/picture/img.zip");
			File c = new File("/mnt/sdcard/WASAP/camera/cmr.zip");

			for (int i = 0; i < fileArray.length; i++)
			{
				if(str.equals("f"))
				{
					if (!fileArray[i].equals(f))
					{
						zipEntry(fileArray[i], sourcePath, zos, str); // 재귀 호출
					}
				}

				else if(str.equals("c"))
				{
					if (!fileArray[i].equals(c))
					{
						zipEntry(fileArray[i], sourcePath, zos, str); // 재귀 호출
					}
				}
			}

		}
		else
		{ // sourcehFile 이 디렉토리가 아닌 경우
			BufferedInputStream bis = null;

			try {
				String sFilePath = sourceFile.getPath();

				//String zipEntryName = sFilePath.substring(sourcePath.length() + 1, sFilePath.length());
				StringTokenizer tok = new StringTokenizer(sFilePath,"/");

				int tok_len = tok.countTokens();
				String zipEntryName=tok.toString();
				while(tok_len != 0){
					tok_len--;
					zipEntryName = tok.nextToken();
				}
				bis = new BufferedInputStream(new FileInputStream(sourceFile));

				ZipEntry zentry = new ZipEntry(zipEntryName);
				zentry.setTime(sourceFile.lastModified());
				zos.putNextEntry(zentry);

				byte[] buffer = new byte[BUFFER_SIZE];
				int cnt = 0;

				while ((cnt = bis.read(buffer, 0, BUFFER_SIZE)) != -1) {
					zos.write(buffer, 0, cnt);
				}
				zos.closeEntry();
			} finally {
				if (bis != null) {
					bis.close();
				}
			}
		}
	}



	@Override
	protected void onDestroy() {
		final boolean isTable = DbHelper.getInstance(activity).isTable();
		if (isTable) {
			File data = Environment.getDataDirectory();

			String currentDBPath = "//data//" + JHelper.getPackageName(activity)
					+ "//databases//" + DbHelper._DB_NAME;
			File currentDB = new File(data, currentDBPath);
			File backUpDB = new File(Config.path2, "/temp");
			if (!backUpDB.exists()) {
				backUpDB.mkdirs();
			}
			File backupDB = new File(backUpDB, String.valueOf("WASAP" + ".sqlite"));
			try {
				backupDB.createNewFile();
			} catch (IOException e) {
				e.printStackTrace();
			}
			try {
				JHelper.fileCopy(currentDB, backupDB);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		super.onDestroy();
	}


/*	private static final int COMPRESSION_LEVEL = 8;
	private static final int BUFFER_SIZE = 1024 * 2;

	public static void zip(String sourcePath, String output) throws Exception {

		// 압축 대상(sourcePath)이 디렉토리나 파일이 아니면 리턴한다.
		File sourceFile = new File(sourcePath);
		if (!sourceFile.isFile() && !sourceFile.isDirectory()) {
			throw new Exception("압축 대상의 파일을 찾을 수가 없습니다.");
		}

		FileOutputStream fos = null;
		BufferedOutputStream bos = null;
		ZipOutputStream zos = null;

		try {
			fos = new FileOutputStream(output); // FileOutputStream
			bos = new BufferedOutputStream(fos); // BufferedStream
			zos = new ZipOutputStream(bos); // ZipOutputStream
			zos.setLevel(COMPRESSION_LEVEL); // 압축 레벨 - 최대 압축률은 9, 디폴트 8
			zipEntry(sourceFile, sourcePath, zos); // Zip 파일 생성
			zos.finish(); // ZipOutputStream finish
		} finally {
			if (zos != null) {
				zos.close();
			}
			if (bos != null) {
				bos.close();
			}
			if (fos != null) {
				fos.close();
			}
		}
	}

	*//**
	 * 압축
	 *
	 * @param sourceFile
	 * @param sourcePath
	 * @param zos
	 * @throws Exception
	 *//*
	private static void zipEntry(File sourceFile, String sourcePath, ZipOutputStream zos) throws Exception {
		// sourceFile 이 디렉토리인 경우 하위 파일 리스트 가져와 재귀호출
		if (sourceFile.isDirectory()) {
			if (sourceFile.getName().equalsIgnoreCase(".metadata")) { // .metadata 디렉토리 return
				return;
			}
			File[] fileArray = sourceFile.listFiles(); // sourceFile 의 하위 파일 리스트
			for (int i = 0; i < fileArray.length; i++) {
				*//*if(!fileArray[i].equals("img.zip"))
				{*//*
					zipEntry(fileArray[i], sourcePath, zos); // 재귀 호출
				//}
			}
		} else { // sourcehFile 이 디렉토리가 아닌 경우
			BufferedInputStream bis = null;
			try {
				String sFilePath = sourceFile.getPath();
				String zipEntryName = sFilePath.substring(sourcePath.length() + 1, sFilePath.length());

				bis = new BufferedInputStream(new FileInputStream(sourceFile));
				ZipEntry zentry = new ZipEntry(zipEntryName);
				zentry.setTime(sourceFile.lastModified());
				zos.putNextEntry(zentry);

				byte[] buffer = new byte[BUFFER_SIZE];
				int cnt = 0;
				while ((cnt = bis.read(buffer, 0, BUFFER_SIZE)) != -1) {
					zos.write(buffer, 0, cnt);
				}
				zos.closeEntry();
			} finally {
				if (bis != null)

				{
					bis.close();
				}
			}
		}
	}*/




}
