package com.example.samuraitravel.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.form.HouseEditForm;
import com.example.samuraitravel.form.HouseRegisterForm;
import com.example.samuraitravel.repository.HouseRepository;

@Service
public class HouseService {
	private final HouseRepository houseRepository;
	
	public HouseService(HouseRepository houseRepository) {
		this.houseRepository=houseRepository;
	}
	
	public Page<House> findAllHouses(Pageable pageable){
		return houseRepository.findAll(pageable);
	}
	
	public Page<House> findHousesByNameLike(String keyword, Pageable pageable){
		return houseRepository.findByNameLike("%"+keyword+"%", pageable);
	}
	
	public Optional<House> findHouseById(Integer id){
		return houseRepository.findById(id);
	}
	
	public long countHouses() {
		return houseRepository.count();
	}
	
	public House findFirstHouseByOrderByIdDesc() {
		return houseRepository.findFirstByOrderByIdDesc();
	}
	
	public Page<House> findHousesByNameLikeOrAddressLikeOrderByCreatedAtDesc(String nameKeyword, String addressKeyword, Pageable pageable){
		return houseRepository.findByNameLikeOrAddressLikeOrderByCreatedAtDesc("%"+nameKeyword+"%", "%"+addressKeyword+"%", pageable);
	}
	
	public Page<House> findHousesByNameLikeOrAddressLikeOrderByPriceAsc(String nameKeyword, String addressKeyword, Pageable pageable){
		return houseRepository.findByNameLikeOrAddressLikeOrderByPriceAsc("%"+nameKeyword+"%", "%"+addressKeyword+"%", pageable);
	}
	
	public Page<House> findHousesByAddressLikeOrderByCreatedAtDesc(String area, Pageable pageable){
		return houseRepository.findByAddressLikeOrderByCreatedAtDesc("%"+area+"%", pageable);
	}
	
	public Page<House> findHousesByAddressLikeOrderByPriceAsc(String area, Pageable pageable){
		return houseRepository.findByAddressLikeOrderByPriceAsc("%"+area+"%", pageable);
	}
	
	public Page<House> findHousesByPriceLessThanEqualOrderByCreatedAtDesc(Integer price, Pageable pageable){
		return houseRepository.findByPriceLessThanEqualOrderByCreatedAtDesc(price, pageable);
	}
	
	public Page<House> findHousesByPriceLessThanEqualOrderByPriceAsc(Integer price, Pageable pageable){
		return houseRepository.findByPriceLessThanEqualOrderByPriceAsc(price, pageable);

	}
	
	public Page<House> findAllHousesByOrderByCreatedAtDesc(Pageable pageable){
		return houseRepository.findAllByOrderByCreatedAtDesc(pageable);
	}
	
	public Page<House> findAllHousesByOrderByPriceAsc(Pageable pageable){
		return houseRepository.findAllByOrderByPriceAsc(pageable);
	}
	
	public List<House> findTop8HousesByOrderByCreatedAtDesc(){
		return houseRepository.findTop8ByOrderByCreatedAtDesc();
	}
	
	public List<House> findTop3HousesByOrderByReservationCountDesc(){
		return houseRepository.findAllByOrderByReservationCountDesc(PageRequest.of(0,  3));
	}
	
	@Transactional
	public void createHouse(HouseRegisterForm houseRegisterForm) {
		House house=new House();
		MultipartFile imageFile=houseRegisterForm.getImageFile();
		
		if(!imageFile.isEmpty()) {
			String imageName=imageFile.getOriginalFilename();
			String hashedImageName=generateNewFileName(imageName);
			Path filePath=Paths.get("src/main/resources/static/storage/"+hashedImageName);
			copyImageFile(imageFile, filePath);
			house.setImageName(hashedImageName);
		}
		
		house.setName(houseRegisterForm.getName());
		house.setDescription(houseRegisterForm.getDescription());
		house.setPrice(houseRegisterForm.getPrice());
		house.setCapacity(houseRegisterForm.getCapacity());
		house.setPostalCode(houseRegisterForm.getPostalCode());
		house.setAddress(houseRegisterForm.getAddress());
		house.setPhoneNumber(houseRegisterForm.getPhoneNumber());
		
		houseRepository.save(house);
	}
	
	@Transactional
	public void updateHouse(HouseEditForm houseEditForm, House house) {
		MultipartFile imageFile=houseEditForm.getImageFile();
		
		if(!imageFile.isEmpty()) {
			String imageName=imageFile.getOriginalFilename();
			String hashedImageName=generateNewFileName(imageName);
			Path filePath=Paths.get("src/main/resources/static/storage/"+hashedImageName);
			copyImageFile(imageFile, filePath);
			house.setImageName(hashedImageName);
		}
		
		house.setName(houseEditForm.getName());
		house.setDescription(houseEditForm.getDescription());
		house.setPrice(houseEditForm.getPrice());
		house.setCapacity(houseEditForm.getCapacity());
		house.setPostalCode(houseEditForm.getPostalCode());
		house.setAddress(houseEditForm.getAddress());
		house.setPhoneNumber(houseEditForm.getPhoneNumber());
		
		houseRepository.save(house);
	}
	
	@Transactional
	public void deleteHouse(House house) {
		houseRepository.delete(house);
	}
	
	public String generateNewFileName(String fileName) {
		String[] fileNames=fileName.split("\\.");
		
		for(int i=0; i<fileNames.length-1; i++) {
			fileNames[i]=UUID.randomUUID().toString();
		}
		
		String hashedFileName=String.join(".", fileNames);
		return hashedFileName;
	}
	
	public void copyImageFile(MultipartFile imageFile, Path filePath) {
		try {
			Files.copy(imageFile.getInputStream(), filePath);
		}catch(IOException e) {
			e.printStackTrace();
		}
	}
	
}
