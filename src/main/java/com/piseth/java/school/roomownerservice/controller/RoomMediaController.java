package com.piseth.java.school.roomownerservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebInputException;

import com.piseth.java.school.roomownerservice.domain.Room;
import com.piseth.java.school.roomownerservice.dto.RoomResponse;
import com.piseth.java.school.roomownerservice.service.RoomMediaService;
import com.piseth.java.school.roomownerservice.service.security.CurrentOwnerIdService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
@RequiredArgsConstructor
@RequestMapping("api/rooms")
@RestController
public class RoomMediaController {
	
	private final RoomMediaService mediaService;
	private final CurrentOwnerIdService currentOwnerIdService;
	@PostMapping(value = "/{id}/photos",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.OK)
	public Mono<RoomResponse> uploadPhotos(@PathVariable final String id,@RequestPart("files") final Flux<FilePart> files)
	{
		return currentOwnerIdService.getCurrentOwnerId()
				.flatMap(ownerId->mediaService.uploadRoomPhotos(id, ownerId, files));
//				.switchIfEmpty(Mono.error(new ServerWebInputException("Files are required!!")));
	}
	@GetMapping(value = "/{id}/photos")
	public Mono<RoomResponse> getPhotos(@PathVariable final String id){
		return currentOwnerIdService.getCurrentOwnerId()
				.flatMap(ownerId->mediaService.getRoomWithPhotoUrls(id, ownerId));
	}
	
	@DeleteMapping(value = "/{id}/photos")
	public Mono<RoomResponse> deletePhotos(@PathVariable final String id,@RequestParam final String objectKey){
		if(objectKey==null || objectKey.isBlank()) {
			return Mono.error(new ServerWebInputException("ObjectKey is required!!"));
		}
		return currentOwnerIdService.getCurrentOwnerId()
				.flatMap(ownerId->mediaService.deleteRoomPhoto(id, ownerId, objectKey));
	}

}
